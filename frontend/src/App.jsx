import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import ProductCard from './components/ProductCard';
import AuthModal from './components/AuthModal';
import CartDrawer from './components/CartDrawer';
import CheckoutModal from './components/CheckoutModal';
import OrdersModal from './components/OrdersModal';
import NotificationModal from './components/NotificationModal';
import AiChatModal from './components/AiChatModal';

import { authService } from './services/authService';
import { productService } from './services/productService';
import { cartService } from './services/cartService';
import { notificationService } from './services/notificationService';

function App() {
  const [user, setUser] = useState(() => authService.getCurrentUser());
  const [categories, setCategories] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Search & Filter
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');

  // Cart
  const [cart, setCart] = useState({ items: [], totalAmount: 0, totalItems: 0 });

  // Modals
  const [isAuthOpen, setIsAuthOpen] = useState(false);
  const [isCartOpen, setIsCartOpen] = useState(false);
  const [isCheckoutOpen, setIsCheckoutOpen] = useState(false);
  const [isOrdersOpen, setIsOrdersOpen] = useState(false);
  const [isNotificationsOpen, setIsNotificationsOpen] = useState(false);
  const [isAiOpen, setIsAiOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  // Initial Load: Categories & Products
  useEffect(() => {
    loadCategories();
    loadProducts();
  }, []);

  // Reload products when selected category changes
  useEffect(() => {
    loadProducts(selectedCategory, searchTerm);
  }, [selectedCategory]);

  // Load cart & notifications when user changes
  useEffect(() => {
    if (user?.userId) {
      loadCart(user.userId);
      loadUnreadNotifications(user.userId);
    } else {
      setCart({ items: [], totalAmount: 0, totalItems: 0 });
      setUnreadCount(0);
    }
  }, [user]);

  const loadUnreadNotifications = async (userId) => {
    try {
      const count = await notificationService.getUnreadCount(userId);
      setUnreadCount(count || 0);
    } catch (err) {
      console.error('Failed to load unread notifications', err);
    }
  };

  const loadCategories = async () => {
    try {
      const data = await productService.getCategories();
      setCategories(data || []);
    } catch (err) {
      console.error('Failed to load categories', err);
    }
  };

  const loadProducts = async (catId = selectedCategory, kw = searchTerm) => {
    setLoading(true);
    setError('');
    try {
      const data = await productService.getProducts({
        categoryId: catId,
        keyword: kw,
        page: 0,
        size: 20
      });
      setProducts(data?.content || []);
    } catch (err) {
      console.error('Failed to load products', err);
      setError('Could not connect to API Gateway or Product Service.');
    } finally {
      setLoading(false);
    }
  };

  const loadCart = async (userId) => {
    try {
      const data = await cartService.getCart(userId);
      setCart(data || { items: [], totalAmount: 0, totalItems: 0 });
    } catch (err) {
      console.error('Failed to load cart', err);
    }
  };

  const handleSearch = () => {
    loadProducts(selectedCategory, searchTerm);
  };

  const handleAddToCart = async (product) => {
    if (!user) {
      setIsAuthOpen(true);
      return;
    }

    try {
      const updatedCart = await cartService.addToCart({
        userId: user.userId,
        productId: product.id,
        productName: product.name,
        price: product.price,
        quantity: 1,
        imageUrl: product.imageUrl
      });
      setCart(updatedCart);
    } catch (err) {
      alert('Failed to add item to cart: ' + err.message);
    }
  };

  const handleUpdateCartQuantity = async (itemId, quantity) => {
    if (!user?.userId) return;
    try {
      const updatedCart = await cartService.updateItemQuantity(user.userId, itemId, quantity);
      setCart(updatedCart);
    } catch (err) {
      alert('Failed to update quantity: ' + err.message);
    }
  };

  const handleRemoveCartItem = async (itemId) => {
    if (!user?.userId) return;
    try {
      const updatedCart = await cartService.removeItem(user.userId, itemId);
      setCart(updatedCart);
    } catch (err) {
      alert('Failed to remove item: ' + err.message);
    }
  };

  const handleClearCart = async () => {
    if (!user?.userId) return;
    try {
      await cartService.clearCart(user.userId);
      setCart({ items: [], totalAmount: 0, totalItems: 0 });
    } catch (err) {
      alert('Failed to clear cart: ' + err.message);
    }
  };

  const handleProceedToCheckout = () => {
    if (!user) {
      setIsCartOpen(false);
      setIsAuthOpen(true);
      return;
    }
    setIsCartOpen(false);
    setIsCheckoutOpen(true);
  };

  const handleOrderSuccess = () => {
    // Refresh cart, products & notifications
    if (user?.userId) {
      loadCart(user.userId);
      // Wait 1 second for Kafka consumer to dispatch notification
      setTimeout(() => loadUnreadNotifications(user.userId), 1000);
    }
    loadProducts(selectedCategory, searchTerm);
  };

  const handleLogout = () => {
    authService.logout();
    setUser(null);
    setCart({ items: [], totalAmount: 0, totalItems: 0 });
    setUnreadCount(0);
  };

  return (
    <div className="app-container">
      {/* Amazon Navigation Bar */}
      <Navbar
        user={user}
        cartCount={cart?.totalItems || 0}
        unreadNotificationsCount={unreadCount}
        searchTerm={searchTerm}
        setSearchTerm={setSearchTerm}
        onSearch={handleSearch}
        categories={categories}
        selectedCategory={selectedCategory}
        setSelectedCategory={setSelectedCategory}
        onOpenAuth={() => setIsAuthOpen(true)}
        onOpenCart={() => setIsCartOpen(true)}
        onOpenOrders={() => {
          if (!user) {
            setIsAuthOpen(true);
          } else {
            setIsOrdersOpen(true);
          }
        }}
        onOpenNotifications={() => {
          if (!user) {
            setIsAuthOpen(true);
          } else {
            setIsNotificationsOpen(true);
          }
        }}
        onOpenAiAdvisor={() => setIsAiOpen(true)}
        onLogout={handleLogout}
      />

      {/* Main Content Hero & Catalog */}
      <main className="main-content">
        {/* Amazon Hero Banner */}
        <div className="hero-banner">
          <div className="hero-content">
            <h1>Amazon Microservices Marketplace</h1>
            <p>
              Built with Spring Boot 3, Spring Cloud Gateway, React (Vite) & MySQL (Isolated Schemas)
            </p>
          </div>
        </div>

        {/* Section Header */}
        <div className="catalog-header-bar">
          <h2>
            {selectedCategory
              ? `Department: ${categories.find((c) => c.id === selectedCategory)?.name || 'Filtered'}`
              : 'Featured Products'}
            {searchTerm && ` — Results for "${searchTerm}"`}
          </h2>
          <span className="results-count">
            Showing {products.length} {products.length === 1 ? 'result' : 'results'}
          </span>
        </div>

        {/* Product Grid */}
        {loading ? (
          <div className="catalog-loading">
            <div className="spinner"></div>
            <p>Loading products from Product Service...</p>
          </div>
        ) : error ? (
          <div className="catalog-error">
            <span style={{ fontSize: '2rem' }}>⚠️</span>
            <h3>{error}</h3>
            <p>Ensure API Gateway (Port 8080) and Product Service (Port 8082) are running.</p>
            <button className="btn-primary-amazon" onClick={() => loadProducts()}>
              Try Again
            </button>
          </div>
        ) : products.length === 0 ? (
          <div className="catalog-empty">
            <span style={{ fontSize: '2.5rem' }}>🔍</span>
            <h3>No products found</h3>
            <p>Try searching for a different keyword or category.</p>
            <button
              className="btn-primary-amazon"
              onClick={() => {
                setSelectedCategory(null);
                setSearchTerm('');
                loadProducts(null, '');
              }}
            >
              Reset Filters
            </button>
          </div>
        ) : (
          <div className="product-grid">
            {products.map((product) => (
              <ProductCard
                key={product.id}
                product={product}
                onAddToCart={handleAddToCart}
              />
            ))}
          </div>
        )}
      </main>

      {/* Modals & Drawers */}
      <AuthModal
        isOpen={isAuthOpen}
        onClose={() => setIsAuthOpen(false)}
        onAuthSuccess={(authData) => {
          setUser(authData);
        }}
      />

      <CartDrawer
        isOpen={isCartOpen}
        onClose={() => setIsCartOpen(false)}
        cart={cart}
        onUpdateQuantity={handleUpdateCartQuantity}
        onRemoveItem={handleRemoveCartItem}
        onClearCart={handleClearCart}
        onProceedToCheckout={handleProceedToCheckout}
      />

      <CheckoutModal
        isOpen={isCheckoutOpen}
        onClose={() => setIsCheckoutOpen(false)}
        cart={cart}
        user={user}
        onOrderSuccess={handleOrderSuccess}
      />

      <OrdersModal
        isOpen={isOrdersOpen}
        onClose={() => setIsOrdersOpen(false)}
        user={user}
      />

      <NotificationModal
        isOpen={isNotificationsOpen}
        onClose={() => setIsNotificationsOpen(false)}
        user={user}
        onUpdateCount={() => user?.userId && loadUnreadNotifications(user.userId)}
      />

      {/* Floating AI Beauty & Skincare Advisor Launcher */}
      <button
        className="ai-floating-trigger"
        onClick={() => setIsAiOpen(true)}
        title="Open AI Beauty & Skincare Advisor"
      >
        <span className="ai-trigger-icon">✨</span>
        <span className="ai-trigger-label">AI Beauty Advisor</span>
      </button>

      {/* AI Beauty & Skincare Modal */}
      <AiChatModal
        isOpen={isAiOpen}
        onClose={() => setIsAiOpen(false)}
        onAddToCart={handleAddToCart}
        user={user}
      />
    </div>
  );
}

export default App;
