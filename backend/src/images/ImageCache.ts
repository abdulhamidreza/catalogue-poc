export type CachedImage = { bytes: Buffer; type: string };

const USER_AGENT = "Mozilla/5.0 (compatible; CatalogueApi/1.0)";

/**
 * The Fake Store image host can take 10+ seconds per file. Images are kept in memory after the
 * first fetch, concurrent requests for one URL share a single upstream call, and a failed URL is
 * not retried until the back-off has passed.
 */
export class ImageCache {
  private readonly images = new Map<string, CachedImage>();
  private readonly inFlight = new Map<string, Promise<CachedImage | null>>();
  private readonly failedAt = new Map<string, number>();

  constructor(
    private readonly fetchImage: typeof fetch = fetch,
    private readonly timeoutMs = 20_000,
    private readonly retryAfterMs = 60_000,
    private readonly maxEntries = 200,
    private readonly now: () => number = Date.now,
  ) {}

  async get(url: string): Promise<CachedImage | null> {
    const cached = this.images.get(url);
    if (cached) return cached;
    const failed = this.failedAt.get(url);
    if (failed !== undefined && this.now() - failed < this.retryAfterMs) return null;
    let pending = this.inFlight.get(url);
    if (!pending) {
      pending = this.load(url).finally(() => this.inFlight.delete(url));
      this.inFlight.set(url, pending);
    }
    return pending;
  }

  warm(urls: string[]): void {
    for (const url of urls) void this.get(url);
  }

  private async load(url: string): Promise<CachedImage | null> {
    try {
      const upstream = await this.fetchImage(fetchableUrl(url), {
        headers: { "user-agent": USER_AGENT, accept: "image/*" },
        signal: AbortSignal.timeout(this.timeoutMs),
      });
      if (!upstream.ok) throw new Error(`image host returned ${upstream.status}`);
      const image = {
        bytes: Buffer.from(await upstream.arrayBuffer()),
        type: upstream.headers.get("content-type") ?? "image/jpeg",
      };
      if (this.images.size >= this.maxEntries) {
        const oldest = this.images.keys().next().value;
        if (oldest !== undefined) this.images.delete(oldest);
      }
      this.images.set(url, image);
      this.failedAt.delete(url);
      return image;
    } catch (error) {
      console.warn("image fetch failed", url, error instanceof Error ? error.message : error);
      this.failedAt.set(url, this.now());
      return null;
    }
  }
}

/** Fake Store paths include `+`, which fetch treats as a space unless it is encoded. */
export function fetchableUrl(url: string): string {
  try {
    const parsed = new URL(url);
    parsed.pathname = parsed.pathname
      .split("/")
      .map((part) => encodeURIComponent(decodeURIComponent(part)))
      .join("/");
    return parsed.toString();
  } catch {
    return url;
  }
}
