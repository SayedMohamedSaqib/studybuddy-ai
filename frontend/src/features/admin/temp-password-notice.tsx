import { KeyRound, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { CopyButton } from '@/components/ui/copy-button'

/** Shows a one-time temporary password. It can't be retrieved again after closing. */
export function TempPasswordNotice({
  name,
  email,
  password,
  onClose,
}: {
  name: string
  email: string
  password: string
  onClose: () => void
}) {
  return (
    <div className="rounded-[var(--radius-card)] border border-warning/40 bg-warning-soft p-4" role="status">
      <div className="flex items-start gap-3">
        <KeyRound className="mt-0.5 size-5 shrink-0 text-warning" aria-hidden="true" />
        <div className="min-w-0 flex-1 space-y-2">
          <p className="text-sm font-semibold text-foreground">Temporary password for {name}</p>
          <p className="text-sm text-muted">
            Share this with {email}. It is shown only once; they will set their own password at first sign-in.
          </p>
          <div className="flex flex-wrap items-center gap-2">
            <code className="rounded-md bg-card px-3 py-1.5 font-mono text-base font-semibold tracking-wider text-foreground">
              {password}
            </code>
            <CopyButton value={password} />
          </div>
        </div>
        <Button variant="ghost" size="icon" onClick={onClose} aria-label="Dismiss">
          <X className="size-4" />
        </Button>
      </div>
    </div>
  )
}
