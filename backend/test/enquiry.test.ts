import path from "node:path";
import { fileURLToPath } from "node:url";
import request from "supertest";
import { describe, expect, it } from "vitest";
import { createApp } from "../src/app.js";
import { configFromEnv } from "../src/config.js";
import type { EnquiryEmail, MailSender } from "../src/enquiry/MailSender.js";
import { FixtureSource } from "../src/sources/FixtureSource.js";

const fixturePath = path.join(
  path.dirname(fileURLToPath(import.meta.url)),
  "../data/products.json",
);

function mailSink(): MailSender & { messages: EnquiryEmail[] } {
  const messages: EnquiryEmail[] = [];
  return {
    messages,
    async send(message) {
      messages.push(message);
    },
  };
}

function appWith(mail: MailSender, rateLimitMax = 60) {
  return createApp({
    config: {
      ...configFromEnv({ FEATURED_PRODUCT_IDS: "11,12,3,18,5" }),
      salesInbox: "sales@localhost",
      smtpFrom: "catalogue@localhost",
      rateLimitMax,
    },
    products: new FixtureSource(fixturePath),
    mail,
  });
}

describe("enquiry", () => {
  it("emails sales once for a valid form", async () => {
    const mail = mailSink();
    const response = await request(appWith(mail)).post("/api/enquiries").send({
      name: "Amina Shah",
      email: "amina@example.com",
      message: "Is the jacket available in green?",
      productId: 3,
    });
    expect(response.status).toBe(201);
    expect(response.body.status).toBe("sent");
    expect(mail.messages).toHaveLength(1);
    expect(mail.messages[0]?.to).toBe("sales@localhost");
    expect(mail.messages[0]?.subject).toContain("Mens Cotton Jacket");
    expect(mail.messages[0]?.text).toContain("amina@example.com");
  });

  it("rejects an invalid email and does not send", async () => {
    const mail = mailSink();
    const response = await request(appWith(mail)).post("/api/enquiries").send({
      name: "Amina Shah",
      email: "not-an-email",
      message: "Hello",
      productId: 3,
    });
    expect(response.status).toBe(400);
    expect(mail.messages).toHaveLength(0);
  });

  it("does not email sales for an unknown product", async () => {
    const mail = mailSink();
    const response = await request(appWith(mail)).post("/api/enquiries").send({
      name: "Amina Shah",
      email: "amina@example.com",
      message: "Hello",
      productId: 404,
    });
    expect(response.status).toBe(404);
    expect(mail.messages).toHaveLength(0);
  });
});
