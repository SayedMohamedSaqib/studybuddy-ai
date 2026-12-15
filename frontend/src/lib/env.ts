/** Build-time settings. In production, VITE_API_BASE_URL is set in Netlify. */
export const env = {
  apiBaseUrl: (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8081/api/v1').replace(/\/$/, ''),
}
