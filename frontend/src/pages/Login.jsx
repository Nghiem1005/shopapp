import { useContext, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext, fetchJson } from '../api';

export default function Login() {
  const { login } = useContext(AuthContext);
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (event) => {
    event.preventDefault();

    try {
      const data = await fetchJson('/api/auth/login', '', {
        method: 'POST',
        body: JSON.stringify({ username, password }),
      });

      login({ username: data.username, role: data.role }, data.token);
      navigate('/');
    } catch (err) {
      setError('Đăng nhập thất bại: Tên đăng nhập hoặc mật khẩu không đúng.');
    }
  };

  return (
    <main className="page login-page">
      <div className="card auth-card">
        <h1>Đăng nhập</h1>
        <p>Đăng nhập bằng tài khoản admin hoặc user.</p>
        <form onSubmit={handleSubmit} className="form-grid">
          <label>
            Tên tài khoản
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="admin hoặc user"
              required
            />
          </label>
          <label>
            Mật khẩu
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="admin123 hoặc user123"
              required
            />
          </label>
          {error && <div className="error-text">{error}</div>}
          <button type="submit">Đăng nhập</button>
        </form>
      </div>
    </main>
  );
}
