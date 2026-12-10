export type AppConfig = {
  port: number;
  featuredProductIds: number[];
  fakeStoreBaseUrl: string;
  smtpHost: string;
  smtpPort: number;
  smtpFrom: string;
  salesInbox: string;
  rateLimitWindowMs: number;
  rateLimitMax: number;
  enquiryRateLimitMax: number;
  imageRateLimitMax: number;
  imageTimeoutMs: number;
  trustProxy: boolean;
};

function intFrom(value: string | undefined, fallback: number): number {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : fallback;
}

export function configFromEnv(env: NodeJS.ProcessEnv = process.env): AppConfig {
  const featuredProductIds = (env.FEATURED_PRODUCT_IDS ?? "11,12,3,18,5")
    .split(",")
    .map((part) => Number(part.trim()))
    .filter((id) => Number.isInteger(id) && id > 0);

  return {
    port: intFrom(env.PORT, 3000),
    featuredProductIds,
    fakeStoreBaseUrl: env.FAKESTORE_BASE_URL ?? "https://fakestoreapi.com",
    smtpHost: env.SMTP_HOST ?? "127.0.0.1",
    smtpPort: intFrom(env.SMTP_PORT, 1025),
    smtpFrom: env.SMTP_FROM ?? "catalogue@localhost",
    salesInbox: env.SALES_INBOX ?? "sales@localhost",
    rateLimitWindowMs: intFrom(env.RATE_LIMIT_WINDOW_MS, 60_000),
    rateLimitMax: intFrom(env.RATE_LIMIT_MAX, 60),
    enquiryRateLimitMax: intFrom(env.ENQUIRY_RATE_LIMIT_MAX, 10),
    imageRateLimitMax: intFrom(env.IMAGE_RATE_LIMIT_MAX, 300),
    imageTimeoutMs: intFrom(env.IMAGE_TIMEOUT_MS, 20_000),
    trustProxy: env.TRUST_PROXY === "1" || env.TRUST_PROXY === "true",
  };
}
