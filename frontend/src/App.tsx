import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { AppLayout } from './components/AppLayout'
import { ProtectedRoute } from './router/ProtectedRoute'
import { HomePage } from './pages/HomePage'
import { MastersPage, ServicesPage } from './pages/CatalogPages'
import { LoginPage, RegisterPage } from './pages/AuthPages'
import { AccountPage } from './pages/AccountPages'
import { BookingPage } from './pages/BookingPage'
import { AdminPage } from './pages/AdminPage'
import { AftercarePage } from './pages/AftercarePage'
import './App.css'

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route element={<AppLayout />}>
            <Route index element={<HomePage />} />
            <Route path="services" element={<ServicesPage />} />
            <Route path="masters" element={<MastersPage />} />
            <Route path="login" element={<LoginPage />} />
            <Route path="register" element={<RegisterPage />} />

            <Route element={<ProtectedRoute roles={['USER', 'ADMIN', 'TATTOO_MASTER']} />}>
              <Route path="account" element={<AccountPage />} />
              <Route path="booking" element={<BookingPage />} />
            </Route>

            <Route element={<ProtectedRoute roles={['USER']} />}>
              <Route path="aftercare" element={<AftercarePage />} />
            </Route>

            <Route element={<ProtectedRoute roles={['ADMIN']} />}>
              <Route path="admin" element={<AdminPage />} />
            </Route>

            <Route path="*" element={<HomePage />} />
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
