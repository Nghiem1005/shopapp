import { useContext, useState } from 'react';
import { AuthContext, fetchJson } from '../api';

export default function OrderCreate() {
  const { authToken, cart, updateCartItem, clearCart } = useContext(AuthContext);
  const [customerName, setCustomerName] = useState('');
  const [customerPhone, setCustomerPhone] = useState('');
  const [customerAddress, setCustomerAddress] = useState('');
  const [note, setNote] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!cart.length) {
      setError('Giỏ hàng trống. Vui lòng thêm sản phẩm trước khi tạo đơn.');
      return;
    }

    const request = {
      customerName,
      customerPhone,
      customerAddress,
      note,
      items: cart.map((item) => ({ productId: item.productId, quantity: item.quantity })),
    };

    try {
      const data = await fetchJson('/api/orders', authToken, {
        method: 'POST',
        body: JSON.stringify(request),
      });
      setMessage(`Đơn hàng ${data.id} tạo thành công.`);
      setError('');
      clearCart();
      setCustomerName('');
      setCustomerPhone('');
      setCustomerAddress('');
      setNote('');
    } catch (err) {
      setError(err.message);
      setMessage('');
    }
  };

  return (
    <main className="page order-page">
      <section className="section card">
        <h2>Tạo đơn hàng</h2>
        <p>Kiểm tra giỏ hàng và gửi đơn.</p>
        {message && <div className="success-text">{message}</div>}
        {error && <div className="error-text">{error}</div>}
        <div className="grid-2">
          <div className="card cart-card">
            <h3>Giỏ hàng</h3>
            {cart.length === 0 ? (
              <p>Giỏ hàng chưa có sản phẩm.</p>
            ) : (
              <table className="cart-table">
                <thead>
                  <tr>
                    <th>Sản phẩm</th>
                    <th>Số lượng</th>
                  </tr>
                </thead>
                <tbody>
                  {cart.map((item) => (
                    <tr key={item.productId}>
                      <td>{item.productName}</td>
                      <td>
                        <input
                          type="number"
                          min="1"
                          value={item.quantity}
                          onChange={(e) => updateCartItem(item.productId, Number(e.target.value))}
                        />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
          <div className="card form-card">
            <h3>Thông tin khách hàng</h3>
            <form onSubmit={handleSubmit} className="form-grid">
              <label>
                Tên khách hàng
                <input
                  value={customerName}
                  onChange={(e) => setCustomerName(e.target.value)}
                  required
                />
              </label>
              <label>
                Số điện thoại
                <input
                  value={customerPhone}
                  onChange={(e) => setCustomerPhone(e.target.value)}
                />
              </label>
              <label>
                Địa chỉ
                <textarea
                  value={customerAddress}
                  onChange={(e) => setCustomerAddress(e.target.value)}
                />
              </label>
              <label>
                Ghi chú
                <textarea value={note} onChange={(e) => setNote(e.target.value)} />
              </label>
              <button type="submit">Gửi đơn hàng</button>
            </form>
          </div>
        </div>
      </section>
    </main>
  );
}
