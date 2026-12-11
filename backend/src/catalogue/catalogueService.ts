import type { Product } from "../types.js";

export function featuredProducts(all: Product[], ids: number[]): Product[] {
  const byId = new Map(all.map((product) => [product.id, product]));
  return ids.flatMap((id) => {
    const product = byId.get(id);
    return product ? [product] : [];
  });
}

export function categoriesOf(all: Product[]): string[] {
  return [...new Set(all.map((product) => product.category))].sort();
}

export function categoryView(
  all: Product[],
  category: string,
): { topRated: Product[]; additional: Product[] } | null {
  const wanted = category.trim().toLowerCase();
  const matches = all.filter((product) => product.category.toLowerCase() === wanted);
  if (matches.length === 0) {
    return null;
  }
  const sorted = [...matches].sort(
    (left, right) => right.rating.rate - left.rating.rate || left.id - right.id,
  );
  return {
    topRated: sorted.slice(0, 3),
    additional: sorted.slice(3),
  };
}

export function searchProducts(all: Product[], query: string): Product[] {
  const needle = query.trim().toLowerCase();
  return all.filter(
    (product) =>
      product.title.toLowerCase().includes(needle) ||
      product.description.toLowerCase().includes(needle),
  );
}

export function productById(all: Product[], id: number): Product | undefined {
  return all.find((product) => product.id === id);
}

export function forClient(product: Product): Product {
  return { ...product, image: `/api/products/${product.id}/image` };
}
