import { Link } from 'react-router'
import { buttonVariants } from '@/components/ui/button-variants'

export function NotFound() {
  return (
    <div className="flex h-full flex-col items-center justify-center gap-4 p-6 text-center">
      <p className="text-6xl font-extrabold text-primary">404</p>
      <p className="text-lg font-semibold text-foreground">This page doesn't exist.</p>
      <Link to="/" className={buttonVariants()}>
        Go home
      </Link>
    </div>
  )
}
