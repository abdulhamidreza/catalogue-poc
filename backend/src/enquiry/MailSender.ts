export type EnquiryEmail = {
  to: string;
  from: string;
  subject: string;
  text: string;
};

export interface MailSender {
  send(message: EnquiryEmail): Promise<void>;
}
