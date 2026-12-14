export const MAX_IMAGE_BYTES = 5 * 1024 * 1024
export const ALLOWED_IMAGE_TYPES = ["image/jpeg", "image/png", "image/webp"] as const

/** Inserts a Cloudinary thumbnail transformation into a delivery URL. Other URLs are returned unchanged. */
export function thumbnailUrl(url: string, width = 400, height = 300): string {
  const marker = "/upload/"
  const index = url.indexOf(marker)
  if (index === -1) return url
  const transformation = `c_fill,w_${width},h_${height},f_auto,q_auto`
  return `${url.slice(0, index + marker.length)}${transformation}/${url.slice(index + marker.length)}`
}
