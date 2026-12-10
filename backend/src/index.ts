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

app.listen(config.port, "0.0.0.0", () => {
  console.log(`catalogue api listening on ${config.port}`);
});
