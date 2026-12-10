#!/usr/bin/env bash
# Package the API as a Lambda Function URL. Does not require Docker.
set -euo pipefail

REGION="${AWS_REGION:-ap-south-1}"
NAME="catalogue-api"
ROLE_NAME="catalogue-api-lambda"
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"

if ! aws iam get-role --role-name "$ROLE_NAME" >/dev/null 2>&1; then
  aws iam create-role --role-name "$ROLE_NAME" \
    --assume-role-policy-document "file://$(dirname "$0")/lambda-trust.json" >/dev/null
  aws iam attach-role-policy --role-name "$ROLE_NAME" \
    --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
  sleep 10
fi
ROLE_ARN="$(aws iam get-role --role-name "$ROLE_NAME" --query Role.Arn --output text)"

(
  cd "$ROOT/backend"
  npm ci
  npm run bundle:lambda
  rm -f /tmp/catalogue-api.zip
  (cd dist-lambda && zip -qr /tmp/catalogue-api.zip .)
)

ENV='{"Variables":{"PORT":"3000","SMTP_HOST":"log","TRUST_PROXY":"1","FAKESTORE_BASE_URL":"https://fakestoreapi.com","IMAGE_TIMEOUT_MS":"20000","IMAGE_RATE_LIMIT_MAX":"300"}}'

if aws lambda get-function --function-name "$NAME" --region "$REGION" >/dev/null 2>&1; then
  aws lambda update-function-code --function-name "$NAME" --region "$REGION" \
    --zip-file fileb:///tmp/catalogue-api.zip >/dev/null
  aws lambda wait function-updated --function-name "$NAME" --region "$REGION"
  aws lambda update-function-configuration --function-name "$NAME" --region "$REGION" \
    --handler index.handler --timeout 60 --memory-size 1024 --environment "$ENV" >/dev/null
else
  aws lambda create-function --function-name "$NAME" --region "$REGION" \
    --runtime nodejs22.x --architectures arm64 --handler index.handler \
    --zip-file fileb:///tmp/catalogue-api.zip --role "$ROLE_ARN" \
    --timeout 60 --memory-size 1024 --environment "$ENV" >/dev/null
  aws lambda wait function-active --function-name "$NAME" --region "$REGION"
  aws lambda create-function-url-config --function-name "$NAME" --region "$REGION" \
    --auth-type NONE --cors '{"AllowOrigins":["*"],"AllowMethods":["*"],"AllowHeaders":["*"]}' >/dev/null
  aws lambda add-permission --function-name "$NAME" --region "$REGION" \
    --statement-id public-url --action lambda:InvokeFunctionUrl --principal "*" \
    --function-url-auth-type NONE >/dev/null || true
  aws lambda add-permission --function-name "$NAME" --region "$REGION" \
    --statement-id public-invoke --action lambda:InvokeFunction --principal "*" >/dev/null || true
fi

URL="$(aws lambda get-function-url-config --function-name "$NAME" --region "$REGION" --query FunctionUrl --output text)"
echo "API: ${URL}"
