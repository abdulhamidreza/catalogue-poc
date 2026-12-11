import { readFile } from "node:fs/promises";
import path from "node:path";
import express, { type ErrorRequestHandler } from "express";
import rateLimit from "express-rate-limit";
import type { AppConfig } from "./config.js";
import {
  categoriesOf,
  categoryView,
  featuredProducts,
  forClient,
  productById,
  searchProducts,
} from "./catalogue/catalogueService.js";
import { submitEnquiry } from "./enquiry/enquiryService.js";
import type { MailSender } from "./enquiry/MailSender.js";
import { ImageCache } from "./images/ImageCache.js";
import type { ProductSource } from "./sources/ProductSource.js";

export type AppDeps = {
  config: AppConfig;
  products: ProductSource;
  mail: MailSender;
  fetchImage?: typeof fetch;
};

const placeholderPath = path.join(process.cwd(), "data/placeholder.png");
const imagePath = /^\/products\/[^/]+\/image$/;
let placeholder: Promise<Buffer> | undefined;

function placeholderImage(): Promise<Buffer> {
  placeholder ??= readFile(placeholderPath);
  return placeholder;
}

async function packagedImage(id: number): Promise<{ bytes: Buffer; type: string } | null> {
  const file = path.join(process.cwd(), "data/images", `${id}.png`);
  try {
    return { bytes: await readFile(file), type: "image/png" };
  } catch {
    return null;
  }
}

export function createApp(deps: AppDeps) {
  const images = new ImageCache(deps.fetchImage, deps.config.imageTimeoutMs);
  const app = express();
  app.disable("x-powered-by");
  if (deps.config.trustProxy) {
    app.set("trust proxy", 1);
  }
  app.use(express.json({ limit: "32kb" }));

  app.get("/health", (_req, res) => {
    res.json({ ok: true });
  });

  const router = express.Router();
  router.use(
    rateLimit({
      windowMs: deps.config.rateLimitWindowMs,
      limit: deps.config.rateLimitMax,
      standardHeaders: true,
      legacyHeaders: false,
      skip: (req) => imagePath.test(req.path),
    }),
  );
  const imageLimit = rateLimit({
    windowMs: deps.config.rateLimitWindowMs,
    limit: deps.config.imageRateLimitMax,
    standardHeaders: true,
    legacyHeaders: false,
  });

  router.get("/products/featured", async (_req, res, next) => {
    try {
      const all = await deps.products.listProducts();
      const featured = featuredProducts(all, deps.config.featuredProductIds);
      images.warm(featured.map((product) => product.image).filter((url) => url.startsWith("http")));
      res.json({
        source: deps.products.name,
        products: featured.map(forClient),
      });
    } catch (error) {
      next(error);
    }
  });

  router.get("/categories", async (_req, res, next) => {
    try {
      const all = await deps.products.listProducts();
      res.json({ source: deps.products.name, categories: categoriesOf(all) });
    } catch (error) {
      next(error);
    }
  });

  router.get("/categories/:category/products", async (req, res, next) => {
    try {
      const all = await deps.products.listProducts();
      const view = categoryView(all, req.params.category);
      if (!view) {
        res.status(404).json({ error: "No products in that category." });
        return;
      }
      res.json({
        source: deps.products.name,
        category: req.params.category,
        topRated: view.topRated.map(forClient),
        additional: view.additional.map(forClient),
      });
    } catch (error) {
      next(error);
    }
  });

  router.get("/products/search", async (req, res, next) => {
    try {
      const query = typeof req.query.q === "string" ? req.query.q : "";
      if (query.trim().length === 0) {
        res.status(400).json({ error: "Enter a search term." });
        return;
      }
      const all = await deps.products.listProducts();
      res.json({
        source: deps.products.name,
        query,
        products: searchProducts(all, query).map(forClient),
      });
    } catch (error) {
      next(error);
    }
  });

  router.get("/products/:id/image", imageLimit, async (req, res, next) => {
    try {
      const id = Number(req.params.id);
      const all = await deps.products.listProducts();
      const product = productById(all, id);
      if (!product || !product.image.startsWith("http")) {
        res.status(404).json({ error: "Image not found." });
        return;
      }
      const image = (await packagedImage(id)) ?? (await images.get(product.image));
      if (!image) {
        res.setHeader("Content-Type", "image/png");
        res.setHeader("Cache-Control", "no-store");
        res.setHeader("X-Image-Fallback", "placeholder");
        res.send(await placeholderImage());
        return;
      }
      res.setHeader("Content-Type", image.type);
      res.setHeader("Cache-Control", "public, max-age=2592000, immutable");
      res.send(image.bytes);
    } catch (error) {
      next(error);
    }
  });

  router.get("/products/:id", async (req, res, next) => {
    try {
      const id = Number(req.params.id);
      if (!Number.isInteger(id)) {
        res.status(400).json({ error: "Product id must be a number." });
        return;
      }
      const all = await deps.products.listProducts();
      const product = productById(all, id);
      if (!product) {
        res.status(404).json({ error: "Product not found." });
        return;
      }
      res.json({ source: deps.products.name, product: forClient(product) });
    } catch (error) {
      next(error);
    }
  });

  const enquiryLimit = rateLimit({
    windowMs: deps.config.rateLimitWindowMs,
    limit: deps.config.enquiryRateLimitMax,
    standardHeaders: true,
    legacyHeaders: false,
  });

  router.post("/enquiries", enquiryLimit, async (req, res, next) => {
    try {
      const all = await deps.products.listProducts();
      const result = await submitEnquiry(
        req.body,
        all,
        deps.mail,
        deps.config.salesInbox,
        deps.config.smtpFrom,
      );
      if (!result.ok) {
        res.status(result.status).json({ error: result.error });
        return;
      }
      res.status(201).json({ status: "sent" });
    } catch (error) {
      next(error);
    }
  });

  app.use("/api", router);

  const onError: ErrorRequestHandler = (error, _req, res, _next) => {
    res.status(500).json({ error: "Something went wrong." });
  };
  app.use(onError);

  return app;
}
