package F4A.web.Model.catalogo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "contenido_imagenes_producto")
public class ProductImageContent {
    @Id
    @Column(name = "imagen_producto_id")
    private Long imageId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "imagen_producto_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private ProductImage image;

    @Column(name = "contenido", nullable = false, columnDefinition = "bytea")
    @JsonIgnore
    private byte[] content;

    protected ProductImageContent() {
        // Requerido por JPA.
    }

    public ProductImageContent(ProductImage image, byte[] content) {
        this.image = image;
        this.content = content;
    }

    public Long getImageId() {
        return imageId;
    }

    public byte[] getContent() {
        return content;
    }
}
