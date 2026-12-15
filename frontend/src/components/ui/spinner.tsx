import { Loader2 } from 'lucide-react'
import { cn } from '@/lib/utils'

export function Spinner({ className }: { className?: string }) {
  return <Loader2 className={cn('size-5 animate-spin', className)} aria-hidden="true" />
}

export function FullPageSpinner() {
  return (
    <div className="flex h-full items-center justify-center text-primary" role="status" aria-label="Loading">
      <Spinner className="size-8" />
    </div>
  )
}
