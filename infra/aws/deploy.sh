#!/usr/bin/env bash
# Deploy the catalogue API image to App Runner. Requires AWS CLI login and Docker.
set -euo pipefail

REGION="${AWS_REGION:-ap-south-1}"
NAME="catalogue-api"
ACCOUNT="$(aws sts get-caller-identity --query Account --output text)"
REPO="${ACCOUNT}.dkr.ecr.${REGION}.amazonaws.com/${NAME}"
ROLE_NAME="AppRunnerECRAccessRole"

aws ecr describe-repositories --repository-names "$NAME" --region "$REGION" >/dev/null 2>&1 \
  || aws ecr create-repository --repository-name "$NAME" --region "$REGION" >/dev/null

if ! aws iam get-role --role-name "$ROLE_NAME" >/dev/null 2>&1; then
  aws iam create-role \
    --role-name "$ROLE_NAME" \
    --assume-role-policy-document "file://$(dirname "$0")/apprunner-ecr-trust.json" >/dev/null
  aws iam attach-role-policy \
    --role-name "$ROLE_NAME" \
    --policy-arn arn:aws:iam::aws:policy/service-role/AWSAppRunnerServicePolicyForECRAccess
  sleep 8
fi
ROLE_ARN="$(aws iam get-role --role-name "$ROLE_NAME" --query Role.Arn --output text)"

aws ecr get-login-password --region "$REGION" \
  | docker login --username AWS --password-stdin "${ACCOUNT}.dkr.ecr.${REGION}.amazonaws.com"

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
docker build -t "$NAME" "$ROOT/backend"
docker tag "$NAME:latest" "$REPO:latest"
docker push "$REPO:latest"

SERVICE_ARN="$(aws apprunner list-services --region "$REGION" \
  --query "ServiceSummaryList[?ServiceName=='${NAME}'].ServiceArn | [0]" --output text)"

ENV_JSON='[
  {"Name":"PORT","Value":"3000"},
  {"Name":"SMTP_HOST","Value":"log"},
  {"Name":"TRUST_PROXY","Value":"1"},
  {"Name":"FEATURED_PRODUCT_IDS","Value":"11,12,3,18,5"},
  {"Name":"FAKESTORE_BASE_URL","Value":"https://fakestoreapi.com"},
  {"Name":"IMAGE_TIMEOUT_MS","Value":"20000"},
  {"Name":"IMAGE_RATE_LIMIT_MAX","Value":"300"}
]'

if [ "$SERVICE_ARN" = "None" ] || [ -z "$SERVICE_ARN" ]; then
  aws apprunner create-service --region "$REGION" --cli-input-json "$(cat <<EOF
{
  "ServiceName": "${NAME}",
  "SourceConfiguration": {
    "AuthenticationConfiguration": { "AccessRoleArn": "${ROLE_ARN}" },
    "AutoDeploymentsEnabled": false,
    "ImageRepository": {
      "ImageIdentifier": "${REPO}:latest",
      "ImageRepositoryType": "ECR",
      "ImageConfiguration": {
        "Port": "3000",
        "RuntimeEnvironmentVariables": {
          "PORT": "3000",
          "SMTP_HOST": "log",
          "TRUST_PROXY": "1",
          "FEATURED_PRODUCT_IDS": "11,12,3,18,5",
          "FAKESTORE_BASE_URL": "https://fakestoreapi.com",
          "IMAGE_TIMEOUT_MS": "20000",
          "IMAGE_RATE_LIMIT_MAX": "300"
        }
      }
    }
  },
  "InstanceConfiguration": { "Cpu": "0.25 vCPU", "Memory": "0.5 GB" },
  "HealthCheckConfiguration": {
    "Protocol": "HTTP",
    "Path": "/health",
    "Interval": 10,
    "Timeout": 5,
    "HealthyThreshold": 1,
    "UnhealthyThreshold": 5
  }
}
EOF
)"
else
  aws apprunner start-deployment --region "$REGION" --service-arn "$SERVICE_ARN" >/dev/null
  # Image updates need update-service when AutoDeploymentsEnabled is false
  aws apprunner update-service --region "$REGION" --service-arn "$SERVICE_ARN" \
    --source-configuration "{
      \"AuthenticationConfiguration\": {\"AccessRoleArn\": \"${ROLE_ARN}\"},
      \"AutoDeploymentsEnabled\": false,
      \"ImageRepository\": {
        \"ImageIdentifier\": \"${REPO}:latest\",
        \"ImageRepositoryType\": \"ECR\",
        \"ImageConfiguration\": {
          \"Port\": \"3000\",
          \"RuntimeEnvironmentVariables\": {
            \"PORT\": \"3000\",
            \"SMTP_HOST\": \"log\",
            \"TRUST_PROXY\": \"1\",
            \"FEATURED_PRODUCT_IDS\": \"11,12,3,18,5\",
            \"FAKESTORE_BASE_URL\": \"https://fakestoreapi.com\",
            \"IMAGE_TIMEOUT_MS\": \"20000\",
            \"IMAGE_RATE_LIMIT_MAX\": \"300\"
          }
        }
      }
    }" >/dev/null || true
fi

echo "Waiting for App Runner..."
for _ in $(seq 1 60); do
  STATUS="$(aws apprunner list-services --region "$REGION" \
    --query "ServiceSummaryList[?ServiceName=='${NAME}'].Status | [0]" --output text)"
  URL="$(aws apprunner list-services --region "$REGION" \
    --query "ServiceSummaryList[?ServiceName=='${NAME}'].ServiceUrl | [0]" --output text)"
  echo "  ${STATUS} ${URL}"
  if [ "$STATUS" = "RUNNING" ]; then
    echo "API: https://${URL}"
    exit 0
  fi
  if [ "$STATUS" = "CREATE_FAILED" ] || [ "$STATUS" = "DELETED" ]; then
    echo "Deploy failed: ${STATUS}"
    exit 1
  fi
  sleep 15
done
echo "Timed out waiting for App Runner"
exit 1
