package com.retailflow.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;
	@Column(nullable = false)
	private String movementType;
	@Column(nullable = false)
	private int quantity;
	@Column(nullable = false)
	private int balanceAfter;
	private String referenceType;
	private Long referenceId;
	private LocalDateTime movementDate;
	private String remarks;
	// Getters and Setters
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Product getProduct() {
		return product;
	}
	public void setProduct(Product product) {
		this.product = product;
	}
	public String getMovementType() {
		return movementType;
	}
	public void setMovementType(String movementType) {
		this.movementType = movementType;
	}
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	public int getBalanceAfter() {
		return balanceAfter;
	}
	public void setBalanceAfter(int balanceAfter) {
		this.balanceAfter = balanceAfter;
	}
	public String getReferenceType() {
		return referenceType;
	}
	public void setReferenceType(String referenceType) {
		this.referenceType = referenceType;
	}
	public Long getReferenceId() {
		return referenceId;
	}
	public void setReferenceId(Long referenceId) {
		this.referenceId = referenceId;
	}
	public LocalDateTime getMovementDate() {
		return movementDate;
	}
	public void setMovementDate(LocalDateTime movementDate) {
		this.movementDate = movementDate;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
}