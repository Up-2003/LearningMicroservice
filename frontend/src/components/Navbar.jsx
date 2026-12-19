import React from 'react';

export default function Navbar({
  user,
  cartCount,
  unreadNotificationsCount = 0,
  searchTerm,
  setSearchTerm,
  onSearch,
  categories,
  selectedCategory,
  setSelectedCategory,
  onOpenAuth,
  onOpenCart,
  onOpenOrders,
  onOpenNotifications,
  onOpenAiAdvisor,
  onLogout
}) {
  const handleSubmit = (e) => {
    e.preventDefault();
    onSearch();
  };

  return (
    <header className="amazon-header">
      {/* Top Navbar */}
      <div className="nav-top">
        {/* Brand */}
        <div className="nav-brand" onClick={() => { setSelectedCategory(null); setSearchTerm(''); onSearch(''); }}>
          <span className="brand-title">Ella</span>
          <span className="brand-prime">Shopping</span>
        </div>

        {/* Search Bar */}
        <form className="nav-search-form" onSubmit={handleSubmit}>
          <select
            className="nav-search-category"
            value={selectedCategory || ''}
            onChange={(e) => {
              const val = e.target.value ? Number(e.target.value) : null;
              setSelectedCategory(val);
            }}
          >
            <option value="">All Departments</option>
            {categories.map((cat) => (
              <option key={cat.id} value={cat.id}>
                {cat.name}
              </option>
            ))}
          </select>

          <input
            type="text"
            className="nav-search-input"
            placeholder="Search shopping..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />

          <button type="submit" className="nav-search-btn" title="Search">
            🔍
          </button>
        </form>

        {/* Right Navigation Actions */}
        <div className="nav-right">
          {/* User Account / Sign In */}
          {user ? (
            <div className="nav-link-item user-menu">
              <span className="nav-line-1">Hello, {user.fullName || user.username}</span>
              <span className="nav-line-2">Account & Lists ▾</span>
              <div className="user-dropdown">
                <p className="dropdown-username"><strong>{user.username}</strong></p>
                <p className="dropdown-email">{user.email}</p>
                <hr />
                <button className="dropdown-btn" onClick={onOpenOrders}>Your Orders</button>
                <button className="dropdown-btn logout" onClick={onLogout}>Sign Out</button>
              </div>
            </div>
          ) : (
            <div className="nav-link-item" onClick={onOpenAuth}>
              <span className="nav-line-1">Hello, Sign in</span>
              <span className="nav-line-2">Account & Lists</span>
            </div>
          )}

          {/* Orders */}
          <div className="nav-link-item" onClick={onOpenOrders}>
            <span className="nav-line-1">Returns</span>
            <span className="nav-line-2">& Orders</span>
          </div>

          {/* Notifications */}
          <div className="nav-link-item nav-bell" onClick={onOpenNotifications} title="Notifications">
            <div className="cart-icon-wrapper">
              <span className="cart-icon" style={{ fontSize: '1.4rem' }}>🔔</span>
              {unreadNotificationsCount > 0 && (
                <span className="cart-count-badge bell-badge">{unreadNotificationsCount}</span>
              )}
            </div>
            <span className="nav-line-2 cart-text">Alerts</span>
          </div>

          {/* Cart */}
          <div className="nav-link-item nav-cart" onClick={onOpenCart}>
            <div className="cart-icon-wrapper">
              <span className="cart-icon">🛒</span>
              <span className="cart-count-badge">{cartCount}</span>
            </div>
            <span className="nav-line-2 cart-text">Cart</span>
          </div>
        </div>
      </div>

      {/* Sub Header / Category Bar */}
      <div className="nav-sub">
        <button
          className={`nav-sub-item ${selectedCategory === null ? 'active' : ''}`}
          onClick={() => { setSelectedCategory(null); }}
        >
          ☰ All Products
        </button>
        <button
          className="nav-sub-item ai-nav-badge"
          onClick={onOpenAiAdvisor}
        >
          ✨ AI Beauty &amp; Skincare Advisor
        </button>
        {categories.map((cat) => (
          <button
            key={cat.id}
            className={`nav-sub-item ${selectedCategory === cat.id ? 'active' : ''}`}
            onClick={() => setSelectedCategory(cat.id)}
          >
            {cat.name}
          </button>
        ))}
      </div>
    </header>
  );
}
