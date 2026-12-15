import { useState } from 'react'
import { Check, Copy } from 'lucide-react'
import { toast } from 'sonner'
import { Button } from './button'

export function CopyButton({ value, label = 'Copy' }: { value: string; label?: string }) {
  const [copied, setCopied] = useState(false)

  async function copy() {
    try {
      await navigator.clipboard.writeText(value)
      setCopied(true)
      setTimeout(() => setCopied(false), 1500)
    } catch {
      toast.error('Could not copy. Select the text and copy it manually.')
    }
  }

  return (
    <Button type="button" variant="outline" size="sm" onClick={copy} aria-label={`${label}: ${value}`}>
      {copied ? <Check className="size-4 text-success" /> : <Copy className="size-4" />}
      {copied ? 'Copied' : label}
    </Button>
  )
}
