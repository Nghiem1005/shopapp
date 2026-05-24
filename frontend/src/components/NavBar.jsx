import { useContext } from 'react';
import { NavLink } from 'react-router-dom';
import { AuthContext } from '../api';

export default function NavBar() {
  const { user, logout } = useContext(AuthContext);

  const adminLinkClass = ({ isActive }) => (isActive ? 'admin-tab active' : 'admin-tab');
  const userLinkClass = ({ isActive }) => (isActive ? 'admin-tab active' : 'admin-tab');

  return (
    <nav className="navbar">
      <div className="navbar-brand">ShopApp</div>
      <div className="navbar-links">
        {user?.role === 'ADMIN' ? (
          <>
            <NavLink to="/admin/products" className={adminLinkClass}>
              Quản lý sản phẩm
            </NavLink>
            <NavLink to="/admin/orders" className={adminLinkClass}>
              Quản lý đơn hàng
            </NavLink>
          </>
        ) : (
          <>
            <NavLink to="/products" className={userLinkClass}>
              Sản phẩm
            </NavLink>
            <NavLink to="/orders/create" className={userLinkClass}>
              Tạo đơn hàng
            </NavLink>
          </>
        )}
      </div>
      <div className="navbar-actions">
        <span className="navbar-user">{user?.username} ({user?.role})</span>
        {user && <button onClick={logout}>Đăng xuất</button>}
      </div>
    </nav>
  );
}
