import { useEffect, useMemo, useState } from 'react';
import { Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { AuthContext } from './api';
import Login from './pages/Login';
import NavBar from './components/NavBar';
import OrderAdmin from './pages/OrderAdmin';
import OrderCreate from './pages/OrderCreate';
import ProductAdmin from './pages/ProductAdmin';
import ProductList from './pages/ProductList';

function RequireAuth({ children, allowRoles }) {
  const auth = JSON.parse(localStorage.getItem('shopapp-user'));
  if (!auth) {
    return <Navigate to="/login" replace />;
  }
  if (allowRoles && !allowRoles.includes(auth.role)) {
    return <Navigate to="/" replace />;
  }
  return children;
}

function App() {
  const navigate = useNavigate();
  const [user, setUser] = useState(
    JSON.parse(localStorage.getItem('shopapp-user')) || null
  );
  const [authToken, setAuthToken] = useState(
    localStorage.getItem('shopapp-auth') || ''
  );
  const [cart, setCart] = useState(
    JSON.parse(localStorage.getItem('shopapp-cart')) || []
  );

  useEffect(() => {
    if (user) {
      localStorage.setItem('shopapp-user', JSON.stringify(user));
      localStorage.setItem('shopapp-auth', authToken);
    } else {
      localStorage.removeItem('shopapp-user');
      localStorage.removeItem('shopapp-auth');
    }
  }, [user, authToken]);

  useEffect(() => {
    localStorage.setItem('shopapp-cart', JSON.stringify(cart));
  }, [cart]);

  const login = (userData, token) => {
    setUser(userData);
    setAuthToken(token);
    navigate('/');
  };

  const logout = () => {
    setUser(null);
    setAuthToken('');
    setCart([]);
    navigate('/login');
  };

  const addToCart = (product) => {
    setCart((current) => {
      const exists = current.find((item) => item.productId === product.id);
      if (exists) {
        return current.map((item) =>
          item.productId === product.id
            ? { ...item, quantity: item.quantity + 1 }
            : item
        );
      }
      return [...current, { productId: product.id, productName: product.name, quantity: 1 }];
    });
  };

  const updateCartItem = (productId, quantity) => {
    setCart((current) =>
      current
        .map((item) =>
          item.productId === productId ? { ...item, quantity } : item
        )
        .filter((item) => item.quantity > 0)
    );
  };

  const clearCart = () => setCart([]);

  const authContextValue = useMemo(
    () => ({ user, authToken, cart, addToCart, updateCartItem, clearCart, login, logout }),
    [user, authToken, cart]
  );

  return (
    <AuthContext.Provider value={authContextValue}>
      {user && <NavBar />}
      <div className="app-shell">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route
            path="/"
            element={
              user ? (
                user.role === 'ADMIN' ? (
                  <Navigate to="/admin/products" replace />
                ) : (
                  <Navigate to="/products" replace />
                )
              ) : (
                <Navigate to="/login" replace />
              )
            }
          />
          <Route
            path="/admin/products"
            element={
              <RequireAuth allowRoles={['ADMIN']}>
                <ProductAdmin />
              </RequireAuth>
            }
          />
          <Route
            path="/admin/orders"
            element={
              <RequireAuth allowRoles={['ADMIN']}>
                <OrderAdmin />
              </RequireAuth>
            }
          />
          <Route
            path="/products"
            element={
              <RequireAuth allowRoles={['USER', 'ADMIN']}>
                <ProductList />
              </RequireAuth>
            }
          />
          <Route
            path="/orders/create"
            element={
              <RequireAuth allowRoles={['USER']}>
                <OrderCreate />
              </RequireAuth>
            }
          />
          <Route path="*" element={<Navigate to={user ? '/' : '/login'} replace />} />
        </Routes>
      </div>
    </AuthContext.Provider>
  );
}

export default App;
