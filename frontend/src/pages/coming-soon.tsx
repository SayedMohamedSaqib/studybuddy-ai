import { Hammer } from 'lucide-react'
import { EmptyState, PageHeader } from '@/components/layout/page'

/** Placeholder for modules that are built in later milestones. */
export function ComingSoon({ title, milestone }: { title: string; milestone: string }) {
  return (
    <>
      <PageHeader title={title} />
      <EmptyState icon={Hammer} title="Coming soon" description={`This part of StudyBuddy AI is being built in milestone ${milestone}.`} />
    </>
  )
}
