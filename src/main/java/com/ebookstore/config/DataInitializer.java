package com.ebookstore.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ebookstore.entity.Book;
import com.ebookstore.entity.Book.BookStatus;
import com.ebookstore.entity.Order;
import com.ebookstore.entity.OrderItem;
import com.ebookstore.entity.User;
import com.ebookstore.repository.BookRepository;
import com.ebookstore.repository.OrderRepository;
import com.ebookstore.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(
            BookRepository bookRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (bookRepository.count() > 0 || userRepository.count() > 0 || orderRepository.count() > 0) {
                return;
            }

            // ── Books ─────────────────────────────────────────────────────────
            bookRepository.save(createBook("The Art of Focus", "James Clear", "Fiction",
                "Master the art of deep work and eliminate distractions to achieve peak productivity.",
                new BigDecimal("24.99"), null, 50,
                "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400",
                true, false, false));

            bookRepository.save(createBook("The Path to Success", "Robin Sharma", "Self-Help",
                "Discover the proven strategies used by the world's most successful people.",
                new BigDecimal("29.99"), new BigDecimal("19.99"), 45,
                "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400",
                true, true, false));

            bookRepository.save(createBook("The Art of Learning", "Josh Waitzkin", "Education",
                "An inner journey to optimal performance from a chess champion and martial arts master.",
                new BigDecimal("22.99"), null, 60,
                "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=400",
                false, false, true));

            bookRepository.save(createBook("Destination Bliss Month", "Sarah Johnson", "Travel",
                "A transformative journey through mindfulness and self-discovery.",
                new BigDecimal("18.99"), null, 40,
                "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400",
                false, false, true));

            bookRepository.save(createBook("Beneath the Stars", "Michael Anderson", "Fiction",
                "A captivating tale of love, loss, and redemption under the night sky.",
                new BigDecimal("26.99"), new BigDecimal("21.99"), 35,
                "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400",
                true, true, false));

            bookRepository.save(createBook("The Final Frontier", "Dr. Neil Armstrong", "Science",
                "Exploring the mysteries of space and humanity's quest for the stars.",
                new BigDecimal("34.99"), new BigDecimal("29.99"), 30,
                "https://images.unsplash.com/photo-1589998059171-988d887df646?w=400",
                true, false, false));

            bookRepository.save(createBook("The Midnight Hour", "James Patterson", "Mystery",
                "A gripping thriller that will keep you on the edge of your seat.",
                new BigDecimal("19.99"), null, 55,
                "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400",
                false, true, false));

            bookRepository.save(createBook("Joy of Motherhood", "Emma Thompson", "Parenting",
                "A heartwarming guide to the beautiful journey of motherhood.",
                new BigDecimal("16.99"), new BigDecimal("12.99"), 42,
                "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=400",
                false, false, true));

            bookRepository.save(createBook("Vanishing House", "Stephen King", "Horror",
                "A spine-chilling tale of a house that appears and disappears mysteriously.",
                new BigDecimal("21.99"), null, 38,
                "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400",
                false, true, false));

            bookRepository.save(createBook("The Last Infidel", "Dan Brown", "Thriller",
                "An international conspiracy thriller with unexpected twists.",
                new BigDecimal("27.99"), new BigDecimal("22.99"), 48,
                "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400",
                true, true, false));

            bookRepository.save(createBook("Atomic Habits", "James Clear", "Self-Help",
                "Tiny changes, remarkable results. Transform your life one habit at a time.",
                new BigDecimal("28.99"), null, 65,
                "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400",
                true, true, false));

            bookRepository.save(createBook("Deep Work", "Cal Newport", "Business",
                "Rules for focused success in a distracted world.",
                new BigDecimal("25.99"), new BigDecimal("20.99"), 52,
                "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400",
                true, false, false));

            bookRepository.save(createBook("Sapiens", "Yuval Noah Harari", "History",
                "A brief history of humankind from the Stone Age to the modern age.",
                new BigDecimal("32.99"), null, 44,
                "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400",
                false, true, false));

            bookRepository.save(createBook("Educated", "Tara Westover", "Biography",
                "A memoir about a young woman who leaves her survivalist family.",
                new BigDecimal("23.99"), new BigDecimal("18.99"), 58,
                "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400",
                false, false, true));

            bookRepository.save(createBook("The Lean Startup", "Eric Ries", "Business",
                "How today's entrepreneurs use continuous innovation to create radically successful businesses.",
                new BigDecimal("29.99"), null, 41,
                "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=400",
                true, false, true));

            User demoUser = new User();
            demoUser.setUsername("demo");
            demoUser.setEmail("demo@ebookstore.com");
            demoUser.setPassword(passwordEncoder.encode("demo"));
            demoUser.setFirstName("Demo");
            demoUser.setLastName("User");
            demoUser.setPhoneNumber("9876543210");
            demoUser.setAddress("221B Baker Street, London");
            demoUser.setRole(User.Role.USER);
            demoUser.setGiftPoints(150);   // seed gift points for demo
            demoUser.setEnabled(true);
            demoUser = userRepository.save(demoUser);

            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setEmail("admin@ebookstore.com");
            adminUser.setPassword(passwordEncoder.encode("admin"));
            adminUser.setFirstName("Store");
            adminUser.setLastName("Admin");
            adminUser.setPhoneNumber("9999999999");
            adminUser.setAddress("1 Admin Street, London");
            adminUser.setRole(User.Role.ADMIN);
            adminUser.setEnabled(true);
            userRepository.save(adminUser);

            Book atomicHabits = bookRepository.findByIsbn(generateIsbn("Atomic Habits")).orElseThrow();
            Book deepWork = bookRepository.findByIsbn(generateIsbn("Deep Work")).orElseThrow();

            Order deliveredOrder = createOrder(
                    demoUser,
                    "ORD-DEMO-1001",
                    Order.OrderStatus.DELIVERED,
                    Order.PaymentMethod.UPI,
                    Order.PaymentStatus.COMPLETED,
                    demoUser.getAddress(),
                    LocalDateTime.now().minusDays(10),
                    atomicHabits,
                    1,
                    deepWork,
                    1);
            orderRepository.save(deliveredOrder);

            Order confirmedOrder = createOrder(
                    demoUser,
                    "ORD-DEMO-1002",
                    Order.OrderStatus.CONFIRMED,
                    Order.PaymentMethod.CREDIT_CARD,
                    Order.PaymentStatus.COMPLETED,
                    demoUser.getAddress(),
                    LocalDateTime.now().minusHours(12),
                    deepWork,
                    1);
            orderRepository.save(confirmedOrder);

            System.out.println("✅ Database initialized with sample books, users, and orders!");
        };
    }

    private Book createBook(String title, String author, String category,
                            String description, BigDecimal price, BigDecimal discountPrice,
                            Integer stockQuantity, String coverImageUrl,
                            boolean featured, boolean bestseller, boolean newArrival) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(generateIsbn(title));
        book.setCategory(category);
        book.setDescription(description);
        book.setPrice(price);
        book.setDiscountPrice(discountPrice);
        book.setStockQuantity(stockQuantity);
        book.setCoverImageUrl(coverImageUrl);
        book.setFeatured(featured);
        book.setBestseller(bestseller);
        book.setNewArrival(newArrival);
        book.setStatus(BookStatus.AVAILABLE);
        return book;
    }
    
    private String generateIsbn(String title) {
        // Generate a simple ISBN-13 format based on title hashcode
        int hash = Math.abs(title.hashCode());
        return String.format("978-%d-%d-%d-%d",
            (hash % 10000),
            (hash % 1000),
            (hash % 100),
            (hash % 10));
    }
    private Order createOrder(User user, String orderNumber, Order.OrderStatus status,
                              Order.PaymentMethod paymentMethod, Order.PaymentStatus paymentStatus,
                              String shippingAddress, LocalDateTime orderDate, Object... itemData) {
        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(orderNumber);
        order.setStatus(status);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(paymentStatus);
        order.setShippingAddress(shippingAddress);
        order.setBillingAddress(shippingAddress);
        order.setOrderDate(orderDate);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (int i = 0; i < itemData.length; i += 2) {
            Book book = (Book) itemData[i];
            Integer quantity = (Integer) itemData[i + 1];

            OrderItem orderItem = new OrderItem();
            orderItem.setBook(book);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(book.getDiscountPrice() != null ? book.getDiscountPrice() : book.getPrice());
            order.addItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(totalAmount);
        return order;
    }
}

// Made with Bob
