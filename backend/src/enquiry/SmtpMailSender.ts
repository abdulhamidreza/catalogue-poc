import nodemailer from "nodemailer";
import type { EnquiryEmail, MailSender } from "./MailSender.js";

export class SmtpMailSender implements MailSender {
  private readonly transport: nodemailer.Transporter;

  constructor(host: string, port: number) {
    this.transport = nodemailer.createTransport({
      host,
      port,
      secure: false,
      tls: { rejectUnauthorized: false },
    });
  }

  async send(message: EnquiryEmail): Promise<void> {
    await this.transport.sendMail({
      to: message.to,
      from: message.from,
      subject: message.subject,
      text: message.text,
    });
  }
}
