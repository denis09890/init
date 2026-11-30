import type { Posting } from '../api/types.ts'
import { useI18n } from '../i18n/context.ts'
import Badge from './Badge.tsx'

interface PostingBadgesProps {
  posting: Posting
}

/** The type, domain and workplace of a posting, and whether it is paid. */
export default function PostingBadges({ posting }: PostingBadgesProps) {
  const { t } = useI18n()
  return (
    <ul className="flex flex-wrap gap-2">
      <li>
        <Badge tone="indigo">{t(`type.${posting.opportunityType}`)}</Badge>
      </li>
      <li>
        <Badge>{t(`domain.${posting.domain}`)}</Badge>
      </li>
      {posting.remoteType !== 'UNKNOWN' && (
        <li>
          <Badge>{t(`remote.${posting.remoteType}`)}</Badge>
        </li>
      )}
      {posting.paid === true && (
        <li>
          <Badge tone="emerald">{t('filters.paid')}</Badge>
        </li>
      )}
      {posting.paid === false && (
        <li>
          <Badge tone="amber">{t('filters.unpaid')}</Badge>
        </li>
      )}
    </ul>
  )
}
