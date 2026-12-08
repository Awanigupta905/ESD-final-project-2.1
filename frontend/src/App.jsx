import { useAuth } from './auth/AuthContext.jsx';
import { LoginPage } from './pages/LoginPage.jsx';
import { SpecialisationsPage } from './pages/SpecialisationsPage.jsx';

export default function App() {
  const { user } = useAuth();
  return user ? <SpecialisationsPage user={user} /> : <LoginPage />;
}
