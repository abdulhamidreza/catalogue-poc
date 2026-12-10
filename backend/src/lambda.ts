import serverless from "serverless-http";
import { configFromEnv } from "./config.js";
import { createApp } from "./app.js";
import { LogMailSender } from "./enquiry/LogMailSender.js";
import { SmtpMailSender } from "./enquiry/SmtpMailSender.js";
import { FakeStoreSource } from "./sources/FakeStoreSource.js";
import { FixtureSource } from "./sources/FixtureSource.js";
import { ResilientProductSource } from "./sources/ResilientProductSource.js";

const config = configFromEnv();
const products = new ResilientProductSource(
  new FakeStoreSource(config.fakeStoreBaseUrl),
  new FixtureSource(),
);
const mail =
  config.smtpHost === "log" ? new LogMailSender() : new SmtpMailSender(config.smtpHost, config.smtpPort);
const app = createApp({ config, products, mail });

export const handler = serverless(app, {
  binary: ["image/png", "image/jpeg", "image/webp", "image/gif", "image/*"],
});
