package onetoone.Services.Store;

import jakarta.persistence.*;
import onetoone.Services.Cards.Cards;

@Entity
@Table(name = "store")

public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToOne
    @JoinColumn(name = "card_id", nullable = false, unique = true)
    private Cards card;

    @Column(nullable = false)
    private int price;

    public Store() {}

    public Store(Cards card, int price) {
        this.card = card;
        this.price = price;
    }

    public int getId() { return id; }

    public Cards getCard() { return card; }

    public void setCard(Cards card) { this.card = card; }

    public int getPrice() { return price; }

    public void setPrice(int price) { this.price = price; }
}
