# E-Commerce Application with MySQL Authentication

A responsive and user-friendly e-commerce application built in Java that allows users to browse products, add items to a shopping cart, and preserve cart data even after restarting the application. **Now includes MySQL-based user authentication system!**

## 🆕 **New Features in MySQL Version**

### 🔐 **User Authentication System**
- **Secure Login/Registration** with password hashing (SHA-256)
- **User Profile Management** with email and full name updates
- **Password Change** functionality
- **Session Management** with automatic logout
- **Database-driven User Storage** in MySQL

### 💾 **Enhanced Persistence**
- **User-specific Cart Data** stored in MySQL database
- **Order History** tracking
- **Multi-user Support** with isolated cart data
- **Automatic Database Setup** with initialization scripts

## Features

### Core Features
- ✅ **Product Catalog**: Browse available products with ID, name, price, and category
- ✅ **Shopping Cart Operations**: Add, remove, update quantities, and clear cart
- ✅ **State Persistence**: Cart data automatically saved and restored using MySQL
- ✅ **Cart Summary**: Display total items, individual costs, and grand total
- ✅ **Responsive Interface**: Clean and user-friendly GUI using Java Swing

### Authentication Features
- 🔐 **Secure User Registration** with validation
- 🔑 **Login System** with password hashing
- 👤 **User Profile Management**
- 🔄 **Session Management**
- 📊 **User-specific Cart Persistence**

### Advanced Features
- 🔍 **Product Search**: Search products by name or category
- 📂 **Category Filtering**: Filter products by Electronics or Accessories
- 🧾 **Checkout System**: Complete checkout with receipt generation
- 💾 **Automatic Save**: Cart automatically saved on app exit
- 🔄 **Cart Restoration**: Previous cart restored on app startup

## 🗄️ **Database Setup**

### Prerequisites
1. **MySQL Server** installed and running
2. **Java Development Kit (JDK)** 11 or higher
3. **MySQL Connector/J** driver

### Database Configuration

1. **Update Database Credentials** in `src/com/ecommerce/database/DatabaseConnection.java`:
   ```java
   private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
   private static final String USERNAME = "root";
   private static final String PASSWORD = "your_mysql_password";
   ```

2. **Run Database Setup**:
   ```bash
   setup_database.bat
   ```
   Or manually execute:
   ```sql
   mysql -u root -p < database_setup.sql
   ```

3. **Download MySQL Connector**:
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Place `mysql-connector-java-8.0.33.jar` in `lib/` folder

## Project Structure

```
src/
├── com/ecommerce/
│   ├── model/
│   │   ├── Product.java          # Product entity
│   │   ├── CartItem.java         # Cart item entity
│   │   └── User.java             # User entity
│   ├── service/
│   │   ├── ProductService.java   # Product management
│   │   ├── ShoppingCartService.java # Cart operations
│   │   └── AuthService.java      # Authentication service
│   ├── database/
│   │   ├── DatabaseConnection.java # MySQL connection
│   │   └── UserDAO.java          # User database operations
│   ├── util/
│   │   └── CartPersistence.java  # Cart persistence (updated for MySQL)
│   ├── ui/
│   │   ├── LoginFrame.java       # Login/Register UI
│   │   └── ECommerceGUI.java     # Main shopping GUI
│   └── console/
│       └── ConsoleApp.java       # Console version
```

## Technology Stack

- **Language**: Java 11
- **Database**: MySQL 8.0+
- **GUI Framework**: Java Swing
- **Database Driver**: MySQL Connector/J 8.0.33
- **JSON Processing**: Google Gson
- **Build Tool**: Maven
- **Persistence**: MySQL Database + JSON fallback
- **Testing**: JUnit 5

## Installation & Setup

### Prerequisites
- Java 11 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher (optional)

### Step 1: Database Setup
1. Install and start MySQL Server
2. Run database setup:
   ```bash
   setup_database.bat
   ```

### Step 2: Download Dependencies
1. Download MySQL Connector/J from: https://dev.mysql.com/downloads/connector/j/
2. Create `lib/` folder in project root
3. Place `mysql-connector-java-8.0.33.jar` in `lib/` folder

### Step 3: Update Configuration
Edit `src/com/ecommerce/database/DatabaseConnection.java` with your MySQL credentials.

### Step 4: Run the Application

**With MySQL (Recommended):**
```bash
run_with_mysql.bat
```

**Manual Compilation:**
```bash
javac -cp ".;src;lib\mysql-connector-java-8.0.33.jar" src/com/ecommerce/model/*.java src/com/ecommerce/service/*.java src/com/ecommerce/util/*.java src/com/ecommerce/database/*.java src/com/ecommerce/ui/*.java src/com/ecommerce/console/*.java
java -cp ".;src;lib\mysql-connector-java-8.0.33.jar" com.ecommerce.ui.LoginFrame
```

## Usage

### 1. **Login/Register**
- **New Users**: Click "Register" to create an account
- **Existing Users**: Login with username and password

### 2. **Default Test Users**
- **Username**: `admin`, **Password**: `admin123`
- **Username**: `testuser`, **Password**: `user123`

### 3. **Shopping Experience**
- Browse products in the "Products" tab
- Add items to cart with quantities
- Manage cart in "Shopping Cart" tab
- Update profile in "Profile" tab

### 4. **User Features**
- **Profile Management**: Update email and full name
- **Password Change**: Secure password updates
- **Logout**: Clean session termination

## Database Schema

### Users Table
```sql
users (
    id, username, email, password_hash, 
    full_name, created_at
)
```

### User Carts Table
```sql
user_carts (
    id, user_id, product_id, product_name, 
    product_price, product_category, quantity
)
```

### Orders Table
```sql
orders (
    id, user_id, total_amount, 
    order_date, status
)
```

### Order Items Table
```sql
order_items (
    id, order_id, product_id, product_name, 
    product_price, quantity, subtotal
)
```

## Security Features

- 🔐 **Password Hashing**: SHA-256 encryption for all passwords
- 🛡️ **SQL Injection Prevention**: Prepared statements
- 🔒 **Session Management**: Secure user sessions
- ✅ **Input Validation**: Username, email, and password validation

## Sample Products

The application comes pre-loaded with sample products:

| ID  | Name              | Price     | Category    |
|-----|-------------------|-----------|-------------|
| 101 | Laptop           | ₹50,000   | Electronics |
| 102 | Mouse             | ₹500      | Electronics |
| 103 | Keyboard          | ₹1,500    | Electronics |
| 104 | Monitor           | ₹12,000   | Electronics |
| 105 | Headphones        | ₹2,000    | Electronics |
| 106 | Webcam            | ₹1,500    | Electronics |
| 107 | USB Cable         | ₹200      | Accessories |
| 108 | Power Bank        | ₹3,000    | Accessories |
| 109 | Phone Case        | ₹500      | Accessories |
| 110 | Tablet            | ₹25,000   | Electronics |
| 111 | Smart Watch       | ₹8,000    | Electronics |
| 112 | Bluetooth Speaker | ₹3,500    | Electronics |

## Key Classes

### Model Classes
- **Product**: Represents a product with ID, name, price, and category
- **CartItem**: Represents an item in the cart with product and quantity
- **User**: Represents a user with authentication details

### Service Classes
- **ProductService**: Manages product catalog and search operations
- **ShoppingCartService**: Handles all cart operations and calculations
- **AuthService**: Manages user authentication and session

### Database Classes
- **DatabaseConnection**: MySQL connection management
- **UserDAO**: User database operations (CRUD)

### UI Classes
- **LoginFrame**: Login and registration interface
- **ECommerceGUI**: Main shopping application with tabs

## Error Handling

The application includes comprehensive error handling for:
- Database connection failures
- Invalid authentication credentials
- SQL query errors
- User input validation
- File I/O operations

## Future Enhancements

Potential bonus features for future versions:
- 🖼️ Image-based product display
- 🎨 Dark mode UI theme
- 🎫 Discount coupon system
- 📊 Sales analytics dashboard
- 👥 Admin panel for product management
- 📦 Order tracking system
- 💳 Payment gateway integration
- 📱 Mobile-responsive design
- 🔄 Multi-language support

## Troubleshooting

### Common Issues

1. **Database Connection Error**:
   - Ensure MySQL is running
   - Check credentials in DatabaseConnection.java
   - Verify database exists

2. **Class Not Found Exception**:
   - Ensure MySQL Connector JAR is in lib/ folder
   - Check classpath includes the JAR

3. **Compilation Errors**:
   - Verify Java 11+ is installed
   - Check all source files are present

### Database Reset
To reset the database:
```bash
mysql -u root -p -e "DROP DATABASE IF EXISTS ecommerce_db;"
setup_database.bat
```

## Testing

Run unit tests:
```bash
mvn test
```

## License

This project is open source and available under the MIT License.
