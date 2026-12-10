import type { EnquiryEmail, MailSender } from "./MailSender.js";

/** Used on App Runner, where Mailpit is not running. Enquiry still succeeds. */
export class LogMailSender implements MailSender {
  async send(message: EnquiryEmail): Promise<void> {
    console.log(
      ["enquiry", `to=${message.to}`, `from=${message.from}`, message.subject, message.text].join("\n"),
    );
  }
}
