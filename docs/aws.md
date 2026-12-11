# AWS

Local review still uses Docker Compose. The live API for a physical phone is a Lambda Function URL in `ap-south-1`:

https://u5jkeckrwjrhlff3lyrwhijj7y0qemyy.lambda-url.ap-south-1.on.aws/

App Runner is the container path when Docker is available.

On AWS, `SMTP_HOST=log`, so an enquiry still returns success and the body is written to CloudWatch instead of Mailpit. No secrets are stored in this repository.

## Lambda Function URL (no Docker)

```bash
aws configure   # or stay logged in with IAM Identity Center
export AWS_REGION=ap-south-1
cd backend && npm ci && npm run bundle:lambda
cd dist-lambda && zip -r ../../infra/aws/function.zip .
./infra/aws/deploy-lambda.sh
```

## App Runner (Docker image)

```bash
export AWS_REGION=ap-south-1
./infra/aws/deploy.sh
```

## Phone and emulator

Set `catalogue.baseUrl` in `local.properties` to the HTTPS URL, then install the debug APK. Do not commit `local.properties`.
