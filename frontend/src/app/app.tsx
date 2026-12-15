import { useEffect, useRef } from 'react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { RouterProvider } from 'react-router'
import { Toaster } from 'sonner'
import { refreshSession } from '@/lib/api/client'
import { ApiError } from '@/lib/api/errors'
import { router } from './router'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      // Don't retry errors the user can't fix by waiting (403, 404, 422...).
      retry: (failureCount, error) =>
        error instanceof ApiError && error.status < 500 ? false : failureCount < 2,
      refetchOnWindowFocus: false,
    },
  },
})

export function App() {
  const started = useRef(false)

  // On page load, try to restore the session from the refresh cookie.
  useEffect(() => {
    if (started.current) return
    started.current = true
    void refreshSession()
  }, [])

  return (
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
      <Toaster richColors position="top-right" closeButton />
    </QueryClientProvider>
  )
}
