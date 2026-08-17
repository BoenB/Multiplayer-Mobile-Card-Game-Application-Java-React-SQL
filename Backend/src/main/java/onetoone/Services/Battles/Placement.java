package onetoone.Services.Battles;

import java.util.Objects;

public final class Placement {
    public final int team;

    public final String username;
    public final int cardId;
    public double x;
    public double y;
    public final int characterId;

    public Placement(int team, String username, int cardId, double x, double y, int characterId) {
        this.team = team;
        this.username = username;
        this.cardId = cardId;
        this.x = x;
        this.y = y;
        this.characterId = characterId;
    }

    @Override
    public String toString() {
        return "Placement{team=" + team +
                ", user='" + username + '\'' +
                ", cardId=" + cardId +
                ", x=" + x +
                ", y=" + y +
                ", characterId=" + characterId +"}";
    }
    public void setX(double x) {
        this.x = x;
    }
    public void setY(double y) {
        this.y = y;
    }

}
