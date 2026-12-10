import { z } from "zod";
import type { Product } from "../types.js";
import type { MailSender } from "./MailSender.js";

const enquirySchema = z.object({
  name: z.string().trim().min(1).max(100),
  email: z.string().trim().email().max(200),
  message: z.string().trim().min(1).max(1000),
  productId: z.number().int().positive(),
});

export type EnquiryResult =
  | { ok: true }
  | { ok: false; status: 400 | 404; error: string };

export async function submitEnquiry(
  body: unknown,
  products: Product[],
  mail: MailSender,
  salesInbox: string,
  fromAddress: string,
): Promise<EnquiryResult> {
  const parsed = enquirySchema.safeParse(body);
  if (!parsed.success) {
    return { ok: false, status: 400, error: "Enter your name, a valid email, and a message." };
  }
  const product = products.find((item) => item.id === parsed.data.productId);
  if (!product) {
    return { ok: false, status: 404, error: "That product is not in the catalogue." };
  }
  await mail.send({
    to: salesInbox,
    from: fromAddress,
    subject: `Enquiry: ${product.title.replace(/[\r\n]/g, " ")}`,
    text: [
      `Product: ${product.title} (#${product.id})`,
      `From: ${parsed.data.name} <${parsed.data.email}>`,
      "",
      parsed.data.message,
    ].join("\n"),
  });
  return { ok: true };
}
