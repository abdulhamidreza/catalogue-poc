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
import type { ProductSource } from "./sources/ProductSource.js";

export type AppDeps = {
  config: AppConfig;
  products: ProductSource;
  mail: MailSender;
};

export function createApp(deps: AppDeps) {
  const app = express();
  app.disable("x-powered-by");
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
    }),
  );

  router.get("/products/featured", async (_req, res, next) => {
    try {
      const all = await deps.products.listProducts();
      res.json({
        source: deps.products.name,
        products: featuredProducts(all, deps.config.featuredProductIds).map(forClient),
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

  router.get("/products/:id/image", async (req, res, next) => {
    try {
      const id = Number(req.params.id);
      const all = await deps.products.listProducts();
      const product = productById(all, id);
      if (!product || !product.image.startsWith("http")) {
        res.status(404).json({ error: "Image not found." });
        return;
      }
      const upstream = await fetch(product.image, { signal: AbortSignal.timeout(5_000) });
      if (!upstream.ok) {
        res.status(502).json({ error: "Image host did not respond." });
        return;
      }
      const bytes = Buffer.from(await upstream.arrayBuffer());
      res.setHeader("Content-Type", upstream.headers.get("content-type") ?? "image/jpeg");
      res.setHeader("Cache-Control", "public, max-age=86400");
      res.send(bytes);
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
