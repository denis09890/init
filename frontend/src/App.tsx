import { Route, Routes } from 'react-router'
import Layout from './components/Layout.tsx'
import ApplicationsPage from './pages/ApplicationsPage.tsx'
import ForYouPage from './pages/ForYouPage.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'
import PostingPage from './pages/PostingPage.tsx'
import PostingsPage from './pages/PostingsPage.tsx'
import PrivacyPage from './pages/PrivacyPage.tsx'
import ProfilePage from './pages/ProfilePage.tsx'
import SavedSearchesPage from './pages/SavedSearchesPage.tsx'
import TermsPage from './pages/TermsPage.tsx'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<PostingsPage />} />
        <Route path="postings/:id" element={<PostingPage />} />
        <Route path="for-you" element={<ForYouPage />} />
        <Route path="applications" element={<ApplicationsPage />} />
        <Route path="searches" element={<SavedSearchesPage />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="privacy" element={<PrivacyPage />} />
        <Route path="terms" element={<TermsPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
