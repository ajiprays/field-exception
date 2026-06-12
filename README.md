# Field Exception Splitter Library 🚀

Pustaka kustom untuk standarisasi dan otomatisasi pemetaan nama field error Java ke nama properti JSON API publik berdasarkan metadata serialisasi yang digunakan aplikasi. Mendukung resolusi nama properti melalui Jackson secara dinamis, dapat dinonaktifkan, dan dapat diperluas melalui implementasi provider kustom untuk mendukung library serialisasi lainnya.

Developed by **Aji Prayitno**.

## 🛠️ Fitur Utama
- **Agnostic & Adaptif**: Otomatis mengikuti versi Spring Boot (minimal java 17) dan Jackson milik aplikasi induk tanpa konflik dependensi.
- **Type-Safe Multi-Field Builder**: Menyusun `ConstraintViolationException` massal bertingkat (*nested paths*) secara mudah dari lapisan *Service*.
- **Passive Advice**: Menghilangkan beban komputasi refleksi di tingkat `@RestControllerAdvice`.

## 📦 Cara Instalasi (pom.xml)
Tambahkan koordinat pustaka ke dalam daftar dependensi aplikasi Anda:

```xml
<dependency>
    <groupId>com.aji_prayitno</groupId>
    <artifactId>field-exception</artifactId>
    <version>1.0.0</version>
</dependency>
```

## ⚙️ Cara Aktivasi
Tambahkan anotasi `@EnableFieldException` di atas kelas utama Spring Boot Anda:

```java
@SpringBootApplication
@EnableFieldException // Mengaktifkan interseptor aspek pustaka
public class MainApplication {
    public static void main(String[] args) {
        SpringApplication.run(MainApplication.class, args);
    }
}
```

## 📝 Contoh Penggunaan Manual (Multiple Fields & Context Enrichment)
```java

@Service
public class OrderService {

    public void prosesChild(OrderDetailDTO orderDetailDto) {
        if (orderDetailDto.getItemId() == null) {
        	throw new FieldException(0, "itemId", "cannot be null.", OrderDetailDTO.class);
        }
    }
    
    public void prosesParent(OrderDTO orderDto) {
    	try {
    	
    		prosesChild(orderDto.getOrderDetail());
    	
    	} catch(FieldException fE) {
    		throw new FieldException(fE, "orderDetail", OrderDTO.class);
    	}
    }
    
    
    public void prosesParent2(OrderDTO orderDto) {
    	for(int idx = 0; idx < orderDto.getOrderDetails().size(); idx++) {
    		try {
    			prosesChild(orderDto.getOrderDetails().get(idx));
    		} catch(FieldException fE) {
    			throw new FieldException(fE, "orderDetails", idx, OrderDTO.class);
    		}
    	}
    }
    
    public void proses(OrderDetailDTO orderDetailDto){
		ErrorFieldBuilder.from(OrderDetailDTO.class)
		.check(() -> orderDetailDto.getItemId() == null, "itemId", "cannot be null.")
		.check(() -> orderDetailDto.getQuantity() == null, "quantityId", "cannot be null.")
		.throwIfErrors(0);
	}
}
```

## Mengganti atau Menonaktifkan Translasi Nama Field

Secara default, Field Exception menyediakan integrasi dengan Jackson melalui `JacksonFieldNameProvider` sehingga nama field pada error akan otomatis mengikuti nama properti JSON yang terekspos ke publik.

Contoh:

```java
public class UserRequest {

    @JsonProperty("first_name")
    private String firstName;

}
```

Ketika terjadi error pada field `firstName`, response akan menggunakan:

```json
{
  "first_name": "wajib diisi"
}
```

bukan:

```json
{
  "firstName": "wajib diisi"
}
```

---

### Menggunakan Fitur Exception Saja (Tanpa Translasi Nama Field)

Library ini juga menyediakan implementasi bawaan `DefaultFieldNameProvider` bagi aplikasi yang hanya ingin menggunakan fitur exception tanpa translasi nama field.

```java
public class DefaultFieldNameProvider implements FieldNameProvider {

    @Override
    public String getField(Class<?> targetClass, String javaFieldName) {
        return javaFieldName;
    }

}
```

Implementasi ini akan selalu mengembalikan nama field Java asli.

Contoh:

```java
private String firstName;
```

akan tetap menghasilkan:

```json
{
  "firstName": "wajib diisi"
}
```

---

### Mengaktifkan DefaultFieldNameProvider

Daftarkan bean berikut pada konfigurasi aplikasi:

```java
@Configuration
public class FieldExceptionConfig {

    @Bean
    @Primary
    public FieldNameProvider fieldNameProvider() {
        return new DefaultFieldNameProvider();
    }

}
```

Dengan konfigurasi tersebut, translasi nama field berbasis Jackson akan dinonaktifkan dan library hanya akan menggunakan fitur exception.

---

### Menggunakan Provider Kustom

Apabila aplikasi menggunakan library serialisasi selain Jackson atau memiliki kebutuhan translasi nama field yang berbeda, buat implementasi `FieldNameProvider` sendiri.

Contoh:

```java
@Component
@Primary
public class CustomFieldNameProvider implements FieldNameProvider {

    @Override
    public String getField(Class<?> targetClass, String javaFieldName) {

        if ("firstName".equals(javaFieldName)) {
            return "first_name";
        }

        if ("lastName".equals(javaFieldName)) {
            return "last_name";
        }

        return javaFieldName;
    }
}
```

Implementasi tersebut akan digunakan oleh Field Exception untuk menentukan nama field yang dikembalikan ke client.

---

### Integrasi dengan Library Serialisasi Lain

Field Exception tidak bergantung pada Jackson. Jackson hanya digunakan sebagai implementasi provider bawaan.

Anda dapat mengintegrasikan library serialisasi lain dengan membuat implementasi `FieldNameProvider` sendiri, misalnya:

* Gson
* JSON-B
* Fastjson
* Moshi
* Framework serialisasi internal perusahaan

Selama implementasi tersebut mengembalikan nama properti publik yang sesuai, seluruh mekanisme Field Exception akan tetap bekerja tanpa perubahan pada kode exception yang sudah ada.

## Integrasi dengan `@RestControllerAdvice`

Field Exception hanya bertugas menyediakan exception dan informasi field error. Untuk mengubah exception tersebut menjadi response API, tangani exception menggunakan `@RestControllerAdvice`.

### Contoh Sederhana

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FieldException.class)
    public ResponseEntity<Map<String, String>> handleFieldException(FieldException exception) {
        return ResponseEntity.badRequest().body(exception.getFieldMessages());
    }

}
```

Contoh response:

```json
{
  "alamat[0].kodePost": "tidak boleh kosong",
  "nama": "tidak boleh kosong"
}
```

---

### Menggunakan Error Response Kustom

Anda juga dapat membungkus field error ke dalam format response yang digunakan aplikasi.

Contoh:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FieldException.class)
    public ResponseEntity<ErrorResponse> handleFieldException(FieldException exception) {

        ErrorResponse response = new ErrorResponse(
                "VALIDATION_ERROR",
                "Validasi gagal",
                exception.getFieldMessages()
        );

        return ResponseEntity.badRequest().body(response);
    }

}
```

Contoh response:

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Validasi gagal",
  "errors": {
    "alamat[0].kodePost": "tidak boleh kosong",
    "nama": "tidak boleh kosong"
  }
}
```

---

### Menggunakan ErrorField Secara Langsung

Apabila ingin mempertahankan struktur yang disediakan library, objek `ErrorField` dapat langsung dikembalikan ke client.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FieldException.class)
    public ResponseEntity<List<ErrorField>> handleFieldException(FieldException exception) {
        return ResponseEntity.badRequest().body(exception.getErrorDetails());
    }

}
```

Contoh Response

```json
[
  {
    "field": {
      "fieldName": "email",
      "index": null,
      "clazz": "com.example.request.RegisterRequest",
      "parent": null
    },
    "message": "Email wajib diisi"
  },
  {
    "field": {
      "fieldName": "password",
      "index": null,
      "clazz": "com.example.request.RegisterRequest",
      "parent": null
    },
    "message": "Password minimal 8 karakter"
  }
]
```

```json
[
  {
    "field": {
      "fieldName": "street",
      "clazz": "com.example.request.AddressRequest",
      "parent": {
        "fieldName": "address",
        "clazz": "com.example.request.UserRequest"
      }
    },
    "message": "Alamat wajib diisi"
  }
]
```

Contoh untuk collection:

```json
[
  {
    "field": {
      "fieldName": "productId",
      "index": 0,
      "clazz": "com.example.request.OrderItemRequest",
      "parent": {
        "fieldName": "items",
        "clazz": "com.example.request.OrderRequest"
      }
    },
    "message": "Produk wajib dipilih"
  }
]
```
---

### Menggunakan Bersama Exception Lain

Field Exception dapat digunakan berdampingan dengan exception lain yang sudah ada di aplikasi.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FieldException.class)
    public ResponseEntity<?> handleFieldException(FieldException exception) {
        // handle field error
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusinessException(BusinessException exception) {
        // handle business error
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception exception) {
        // handle unexpected error
    }

}
```

Dengan pendekatan ini, Field Exception hanya digunakan untuk menangani error yang berkaitan dengan field, sementara exception lainnya tetap mengikuti mekanisme penanganan yang telah digunakan aplikasi.
