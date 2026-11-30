import type { FormEvent, ReactNode } from 'react'
import { DOMAINS, OPPORTUNITY_TYPES, REMOTE_TYPES } from '../api/types.ts'
import type { Company } from '../api/types.ts'
import { useI18n } from '../i18n/context.ts'
import { activeFilterCount, LANGUAGES, PAID_OPTIONS, parseOption, toggle } from '../lib/filters.ts'
import type { FilterPatch, SearchFilters } from '../lib/filters.ts'

interface FilterPanelProps {
  filters: SearchFilters
  companies: Company[]
  onChange: (patch: FilterPatch) => void
  onClear: () => void
}

export default function FilterPanel({ filters, companies, onChange, onClear }: FilterPanelProps) {
  const { t } = useI18n()

  function submitText(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    onChange({ q: String(form.get('q') ?? '').trim(), city: String(form.get('city') ?? '').trim() })
  }

  return (
    <div className="space-y-6">
      {/* The key makes the inputs start over when the URL changes (back button, "clear"). */}
      <form key={`${filters.q}|${filters.city}`} role="search" onSubmit={submitText} className="space-y-3">
        <Field label={t('filters.search')} htmlFor="q">
          <input
            id="q"
            name="q"
            type="search"
            defaultValue={filters.q}
            placeholder={t('filters.searchPlaceholder')}
            className="field"
          />
        </Field>
        <Field label={t('filters.city')} htmlFor="city">
          <input
            id="city"
            name="city"
            type="text"
            defaultValue={filters.city}
            placeholder={t('filters.cityPlaceholder')}
            className="field"
          />
        </Field>
        <button type="submit" className="btn-primary w-full">
          {t('filters.submit')}
        </button>
      </form>

      <fieldset className="space-y-2">
        <legend className="text-sm font-medium">{t('filters.type')}</legend>
        <div className="flex flex-wrap gap-2">
          {OPPORTUNITY_TYPES.map((type) => (
            <button
              key={type}
              type="button"
              className="chip"
              aria-pressed={filters.types.includes(type)}
              onClick={() => onChange({ types: toggle(filters.types, type) })}
            >
              {t(`type.${type}`)}
            </button>
          ))}
        </div>
      </fieldset>

      <fieldset className="space-y-2">
        <legend className="text-sm font-medium">{t('filters.domain')}</legend>
        <div className="flex flex-wrap gap-2">
          {DOMAINS.map((domain) => (
            <button
              key={domain}
              type="button"
              className="chip"
              aria-pressed={filters.domains.includes(domain)}
              onClick={() => onChange({ domains: toggle(filters.domains, domain) })}
            >
              {t(`domain.${domain}`)}
            </button>
          ))}
        </div>
      </fieldset>

      <Field label={t('filters.company')} htmlFor="company">
        <select
          id="company"
          className="field"
          value={filters.company}
          onChange={(event) => onChange({ company: event.target.value })}
        >
          <option value="">{t('filters.allCompanies')}</option>
          {companies.map((company) => (
            <option key={company.slug} value={company.slug}>
              {company.name} ({company.earlyCareerPostings})
            </option>
          ))}
        </select>
      </Field>

      <Field label={t('filters.workplace')} htmlFor="remote">
        <select
          id="remote"
          className="field"
          value={filters.remote}
          onChange={(event) => onChange({ remote: parseOption(event.target.value, REMOTE_TYPES) ?? '' })}
        >
          <option value="">{t('filters.any')}</option>
          {REMOTE_TYPES.map((remote) => (
            <option key={remote} value={remote}>
              {t(`remote.${remote}`)}
            </option>
          ))}
        </select>
      </Field>

      <Field label={t('filters.language')} htmlFor="language">
        <select
          id="language"
          className="field"
          value={filters.language}
          onChange={(event) => onChange({ language: parseOption(event.target.value, LANGUAGES) ?? '' })}
        >
          <option value="">{t('filters.any')}</option>
          {LANGUAGES.map((language) => (
            <option key={language} value={language}>
              {t(`postingLanguage.${language}`)}
            </option>
          ))}
        </select>
      </Field>

      <Field label={t('filters.pay')} htmlFor="paid">
        <select
          id="paid"
          className="field"
          value={filters.paid}
          onChange={(event) => onChange({ paid: parseOption(event.target.value, PAID_OPTIONS) ?? '' })}
        >
          <option value="">{t('filters.any')}</option>
          <option value="true">{t('filters.paid')}</option>
          <option value="false">{t('filters.unpaid')}</option>
        </select>
      </Field>

      <div className="space-y-2">
        <Checkbox
          checked={filters.allLevels}
          onChange={(checked) => onChange({ allLevels: checked })}
          label={t('filters.allLevels')}
        />
        <Checkbox
          checked={filters.outsideRomania}
          onChange={(checked) => onChange({ outsideRomania: checked })}
          label={t('filters.outsideRomania')}
        />
      </div>

      <button type="button" className="btn-secondary w-full" onClick={onClear} disabled={activeFilterCount(filters) === 0}>
        {t('filters.clear')}
      </button>
    </div>
  )
}

interface FieldProps {
  label: string
  htmlFor: string
  children: ReactNode
}

function Field({ label, htmlFor, children }: FieldProps) {
  return (
    <div className="space-y-1">
      <label htmlFor={htmlFor} className="block text-sm font-medium">
        {label}
      </label>
      {children}
    </div>
  )
}

interface CheckboxProps {
  checked: boolean
  onChange: (checked: boolean) => void
  label: string
}

function Checkbox({ checked, onChange, label }: CheckboxProps) {
  return (
    <label className="flex items-start gap-2 text-sm">
      <input
        type="checkbox"
        checked={checked}
        onChange={(event) => onChange(event.target.checked)}
        className="mt-0.5 size-4 rounded accent-indigo-600"
      />
      <span>{label}</span>
    </label>
  )
}
