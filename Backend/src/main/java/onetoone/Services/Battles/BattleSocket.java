package onetoone.Services.Battles;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;

import com.fasterxml.jackson.databind.util.JSONPObject;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Cards.CardsRepository;
import org.json.JSONException;
import org.json.JSONObject;
import netscape.javascript.JSException;
import onetoone.Services.Chat.MessageRepository;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import onetoone.config.SpringEndpointConfigurator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.SimpleTriggerContext;
import org.springframework.stereotype.Controller;
import java.util.concurrent.ConcurrentHashMap;

@Controller      // this is needed for this to be an endpoint to springboot
@ServerEndpoint(value = "/battle/{lobby_id}/{username}",
                configurator = SpringEndpointConfigurator.class)  // this is Websocket url
public class BattleSocket {

    @Autowired
    private PersonRepository personRepo;

    @Autowired
    private CardsRepository cardsRepo;

    private static Map<String, Session> usernameSessionMap = new Hashtable<>();
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, String> usernameLobbyId = new Hashtable<>();
    private static Map<String, Integer> usernameTeamNumberMap = new Hashtable<>();
    private static Map<String, Integer> usernameIndexNumberMap = new Hashtable<>();
    private static final Map<String, Set<String>> lobbyReadyUsers = new Hashtable<>();
    private static final Map<String, Map<Integer, Set<String>>> lobbyForfeitUsers = new Hashtable<>();
    private static final ConcurrentHashMap<String, ConcurrentHashMap<Integer, List<Placement>>> lobbyTeamPlacements = new ConcurrentHashMap<>();
    private static final Map<Placement, Placement> placementVsPlacement = new Hashtable<>();
    private static final Map<String, int[]> lobbyMatchScore = new Hashtable<>();
    private static final Logger logger = LoggerFactory.getLogger(BattleSocket.class);
    private static final double SPEED_TILES_PER_SECOND = 0.5;


    @OnOpen
    public void onOpen(Session session, @PathParam("lobby_id") String lobbyId, @PathParam("username") String username) throws IOException {

        Person person = personRepo.findByUsername(username);
        usernameSessionMap.put(username, session);
        sessionUsernameMap.put(session, username);
        usernameLobbyId.put(username, lobbyId);

        int teamNumber;
        int playerIndex = 0;
        synchronized (usernameLobbyId) {
            int t1 = 0; // Players on team 1
            int t2 = 0; // Players on team 2

            for (Map.Entry<String, String> entry : usernameLobbyId.entrySet()) {
                if (!Objects.equals(entry.getValue(), lobbyId)) continue; // only this lobby

                String user = entry.getKey();
                Session s = usernameSessionMap.get(user);
                if (s != null && s.isOpen()) {
                    playerIndex++;
                    Integer t = usernameTeamNumberMap.get(user);
                    if (t != null) {
                        if (t == 1){
                            t1++;
                        }
                        else if (t == 2){
                            t2++;
                        }
                    }
                }
            }
            if (t1 <= t2) {
                teamNumber = 1;
            } else {
                teamNumber = 2;
            }
            usernameTeamNumberMap.put(username, teamNumber);
            usernameIndexNumberMap.put(username, playerIndex);
        }

        setDisplayDeck(person);
        logger.info("displayDeckCardIds={}",
                person.getDisplayDeck().stream()
                        .map(PersonCard::getCard_Id)
                        .toList()
        );
        JSONObject jsonObject = new JSONObject();
        for (int i = 0; i < person.getDisplayDeck().size(); i++) {
            jsonObject.put("type", "nextCard");
            jsonObject.put("id", person.getDisplayDeck().get(i).getCard_Id());
            jsonObject.put("placingSpot", i);
            sendMessageToPArticularUser(username, jsonObject.toString());
        }
        JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("type", "playerNumber");
            jsonObject2.put("playerNumber", playerIndex);
            sendMessageToPArticularUser(username, jsonObject2.toString());
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {

        // Handle new messages
        logger.info("Recieved: " + message);

        try {
            JSONObject jsonObject = new JSONObject(message);
            String type = jsonObject.getString("type");

            if ("placement".equalsIgnoreCase(type)) {
                int xcoord = jsonObject.getInt("xcoord");
                int ycoord = jsonObject.getInt("ycoord");
                int rawCardId = jsonObject.getInt("cardId");
                int characterId = jsonObject.getInt("characterId");
                int placingSpot = jsonObject.getInt("placingSpot");
                int fieldSpot = jsonObject.getInt("fieldSpot");

                String username = sessionUsernameMap.get(session);
                String lobbyId = usernameLobbyId.get(username);
                Integer team = usernameTeamNumberMap.get(username);

                // Process used to get the correct Card_id
                int cardId = rawCardId;
                Person person = personRepo.findByUsername(username);
                if (person != null && person.getDisplayDeck() != null) {
                    for (PersonCard pc : person.getDisplayDeck()) {
                        if (pc.getId() == rawCardId) {
                            cardId = pc.getCard_Id();
                            break;
                        }
                    }
                }

                Cards base = cardsRepo.findByCardId(cardId);
                if (base == null) {
                    session.getBasicRemote().sendText(
                            new JSONObject()
                                    .put("type", "error")
                                    .put("message", "Invalid card id for placement")
                                    .toString()
                    );
                    return;
                }
                logger.info("Placement x and y:" + xcoord + " " + ycoord);
                Placement placement = new Placement(team, username, cardId, xcoord, ycoord, characterId);
                List<Placement> list = teamPlacements(lobbyId, team);
                logger.info("Placement being added", list);
                synchronized (list) { list.add(placement); }

                JSONObject jsonObject3 = new JSONObject();
                    jsonObject3.put("type", "placeCard");
                    jsonObject3.put("fieldSpot", fieldSpot);
                    jsonObject3.put("cardId", rawCardId);
                    jsonObject3.put("characterId", characterId);
                broadcastToLobby(lobbyId, jsonObject3.toString());

                JSONObject jsonObject2 = new JSONObject();
                Random random = new Random();
                int battleDeckIndex = random.nextInt(person.getBattleDeck().size());
                    jsonObject2.put("type", "nextCard");
                    jsonObject2.put("id", person.getBattleDeck().get(battleDeckIndex).getCard_Id());
                    jsonObject2.put("placingSpot", placingSpot);
                sendMessageToPArticularUser(username, jsonObject2.toString());
            }
            else if ("ready".equalsIgnoreCase(type)) {
                String username = sessionUsernameMap.get(session);
                String lobbyId = usernameLobbyId.get(username);

                // mark this user ready
                synchronized (lobbyReadyUsers) {
                    Set<String> ready = lobbyReadyUsers.get(lobbyId);
                    if (ready == null) {
                        ready = new HashSet<>();
                        lobbyReadyUsers.put(lobbyId, ready);
                    }
                    ready.add(username);
                    logger.info(username + "Added to ready list");
                }
                boolean allReady = true;
                int connectedCount = 0;

                synchronized (lobbyReadyUsers) {
                    Set<String> ready = lobbyReadyUsers.get(lobbyId);
                    synchronized (usernameLobbyId) {
                        for (Map.Entry<String, String> entry : usernameLobbyId.entrySet()) {
                            String id = entry.getValue();
                            if (Objects.equals(id, lobbyId)) {
                                String user = entry.getKey();
                                Session s = usernameSessionMap.get(user);
                                if (s != null && s.isOpen()) {
                                    connectedCount++;
                                    logger.info("Connected count:" + connectedCount);
                                    if (ready == null || !ready.contains(user)) {
                                        allReady = false;
                                    }
                                }
                            }
                        }
                    }
                }

                logger.info("Connected count before checks all ready:" + connectedCount);
                logger.info("Are all Ready?:" + allReady);
                if (connectedCount > 3 && allReady) {
                    synchronized (lobbyReadyUsers) { lobbyReadyUsers.remove(lobbyId); }
                    JSONObject round_start = new JSONObject();
                    for (int i = 0; i < 4; i++) {
                        round_start.put("type", "roundStart");
                        round_start.put("characterId", i);
                        broadcastToLobby(lobbyId, round_start.toString());
                    }
                    logger.info("Lobby {}: ROUND_START", lobbyId);
                    RoundStart(lobbyId);
                }
            }
            else if ("forfeit".equalsIgnoreCase(type)) {
                String username = sessionUsernameMap.get(session);
                String lobbyId = usernameLobbyId.get(username);
                Integer team = usernameTeamNumberMap.get(username);
                if (username == null || lobbyId == null || team == null) {
                    return;
                }

                synchronized (lobbyForfeitUsers) {
                    Map<Integer, Set<String>> byTeam = lobbyForfeitUsers.get(lobbyId);
                    if (byTeam == null) {
                        byTeam = new Hashtable<>();
                        lobbyForfeitUsers.put(lobbyId, byTeam);
                    }

                    Set<String> forfeitors = byTeam.get(team);
                    if (forfeitors == null) {
                        forfeitors = new HashSet<>();
                        byTeam.put(team, forfeitors);
                    }

                    forfeitors.add(username);

                    // End game if two or more from the same team forfeited
                    if (forfeitors.size() >= 2) {
                        String winMsg = new JSONObject().put("type","forfeitWin").toString();
                        String lossMsg = new JSONObject().put("type","forfeitLoss").toString();

                        broadcastToLobbyTeam(lobbyId, team, lossMsg); // forfeiting team loses
                        broadcastToLobbyTeam(lobbyId, 3 - team, winMsg);  // other team wins

                        synchronized (lobbyMatchScore) { lobbyMatchScore.remove(lobbyId); }
                        synchronized (lobbyReadyUsers) { lobbyReadyUsers.remove(lobbyId); }
                        synchronized (lobbyTeamPlacements) { lobbyTeamPlacements.remove(lobbyId); }
                        lobbyForfeitUsers.remove(lobbyId);
                    }
                }
            }

        }
        catch (JSONException exception){
            throw new RuntimeException(exception);
        }

    }

    @OnClose
    public void onClose(Session session) throws IOException {
        logger.info("Entered into Close");

        String username = sessionUsernameMap.get(session);
        String lobbyId = (username != null) ? usernameLobbyId.get(username) : null;

        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
        usernameTeamNumberMap.remove(username);
        usernameLobbyId.remove(username);

        if (lobbyId != null) {
            synchronized (lobbyReadyUsers) {
                Set<String> set = lobbyReadyUsers.get(lobbyId);
                if (set != null) set.remove(username);
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        // Do error handling here
        logger.info("Entered into Error");
        throwable.printStackTrace();
    }

    private void sendMessageToPArticularUser(String username, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        }
        catch (IOException e) {
            logger.info("Exception: " + e.getMessage().toString());
            e.printStackTrace();
        }
    }

    public void setDisplayDeck(Person person) {
        Random random = new Random();
        List<PersonCard> displayCards = new ArrayList<>();

        if (person.getBattleDeck().isEmpty()) {
            person.setDisplayDeck(displayCards);
            return;
        }

        int picks = Math.min(5, person.getBattleDeck().size());
        for (int i = 0; i < picks; i++) {
            int battleDeckIndex = random.nextInt(person.getBattleDeck().size()); // safe: size >= 1
            displayCards.add(person.getBattleDeck().get(battleDeckIndex));
            person.getBattleDeck().remove(battleDeckIndex); // avoid picking the same card again
        }

        person.setDisplayDeck(displayCards);
    }

    private void broadcastToLobby(String lobbyId, String message) {
        usernameLobbyId.forEach((user, id) -> {
            if (id != null && Objects.equals(id, lobbyId)) {
                Session s = usernameSessionMap.get(user);
                if (s != null && s.isOpen()) {
                    try {
                        s.getBasicRemote().sendText(message);
                    }
                    catch (IOException e) {
                        logger.info("Broadcast error: {}", e.getMessage());
                    }
                }
            }
        });
    }

    private void broadcastToLobbyTeam(String lobbyId, int team, String message) {
        usernameLobbyId.forEach((user, id) -> {
            if (id != null && Objects.equals(id, lobbyId)) {
                Integer t = usernameTeamNumberMap.get(user);
                Session s = usernameSessionMap.get(user);
                if (t != null && t == team && s != null && s.isOpen()) {
                    try {
                        s.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        logger.info("Broadcast-to-team error: {}", e.getMessage());
                    }
                }
            }
        });
    }

    private List<Placement> teamPlacements(String lobbyId, int team) {
        ConcurrentHashMap<Integer, List<Placement>> byTeam = lobbyTeamPlacements.get(lobbyId);
        if (byTeam == null) {
            synchronized (lobbyTeamPlacements) {
                byTeam = lobbyTeamPlacements.get(lobbyId);
                if (byTeam == null) {
                    byTeam = new ConcurrentHashMap<>();
                    lobbyTeamPlacements.put(lobbyId, byTeam);
                }
            }
        }

        List<Placement> list = byTeam.get(team);
        if (list == null) {
            synchronized (byTeam) {
                list = byTeam.get(team);
                if (list == null) {
                    list = Collections.synchronizedList(new ArrayList<>());
                    byTeam.put(team, list);
                }
            }
        }
        return list;
    }

    private double distanceBetweenUsers(double x1, double y1, double x2, double y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private Placement nearestEnemy(Placement self, List<Placement> enemies) {
        Placement best = null;
        double bestDist = Double.MAX_VALUE;
        for (Placement e : enemies) {
            double d = distanceBetweenUsers(self.x, self.y, e.x, e.y);
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }

    private Placement fight(String lobbyId, Placement a, Placement b) {

        Cards cardA = cardsRepo.findByCardId(a.cardId);
        Cards cardB = cardsRepo.findByCardId(b.cardId);

        int attackA  = damagePerSecondFor(a.cardId);
        int attackB  = damagePerSecondFor(b.cardId);
        int defenseA = cardA.getDefense();
        int defenseB = cardB.getDefense();
        int healthA  = cardA.getHealth();
        int healthB  = cardB.getHealth();

        int dpsAB = Math.max(1, attackA - defenseB); // Damage Per second A does to B
        int dpsBA = Math.max(1, attackB - defenseA); // Damage Per second B does to A

        double ttkAB = Math.ceil((double) healthB / dpsAB); // Time A takes to kill B
        double ttkBA = Math.ceil((double) healthA / dpsBA); // Time B takes to kill A

        Placement winner;
        Placement loser;

        if (ttkAB < ttkBA) {
            winner = a;
        } else {
            winner = b;
        }

        if (winner == a) {
            loser = b;
        } else {
            loser = a;
        }

        int durationMs;
        if (winner == a) {
            durationMs = (int) (ttkAB * 1000.0);
        } else {
            durationMs = (int) (ttkBA * 1000.0);
        }

        broadcastToLobby(lobbyId, new JSONObject()
                .put("type","attack")
                .put("characterId", a.characterId)
                .put("damageTakenPerSecond", dpsBA)
                .put("time", durationMs).toString());

        broadcastToLobby(lobbyId, new JSONObject()
                .put("type","attack")
                .put("characterId", b.characterId)
                .put("damageTakenPerSecond", dpsAB)
                .put("time", durationMs).toString());

        broadcastToLobby(lobbyId, new JSONObject()
                .put("type", "characterDied")
                .put("characterId", winner.characterId)
                .toString());

        return winner;
    }

    private int damagePerSecondFor(int cardId) {
        return cardsRepo.findByCardId(cardId).getAttack();
    }

    private static double[] meetingPoint(double ax, double ay, double bx, double by) {
        double dx = bx + ax;
        double dy = by + ay;

        double x = dx / 2;
        double y = dy / 2;
        logger.info("Meeting point x and y: " + x + " " + y);

        return new double[]{x, y};
    }

    public void RoundStart(String lobbyId) {
        List<Placement> alive1 = new ArrayList<>();
        List<Placement> alive2 = new ArrayList<>();

        int winnerTeam = -1;
        int lastStanding = -1;

        synchronized (lobbyTeamPlacements) {
            Map<Integer, List<Placement>> byTeam = lobbyTeamPlacements.get(lobbyId);

            // Holds copies of placements for each team
            List<Placement> t1 = new ArrayList<>(byTeam.getOrDefault(1, Collections.emptyList()));
            List<Placement> t2 = new ArrayList<>(byTeam.getOrDefault(2, Collections.emptyList()));

            alive1.addAll(t1);
            alive2.addAll(t2);

            // Characters keep fighting until one team is empty
            while (!alive1.isEmpty() && !alive2.isEmpty()) {

                placementVsPlacement.clear();

                // Creates a list
                for (Placement a : alive1) {
                    placementVsPlacement.put(a, nearestEnemy(a, alive2));
                }

                // Battle until one team has no characters left
                for (Placement p : placementVsPlacement.keySet()){
                    Placement t1C = p; // Character on team 1
                    Placement t2C = placementVsPlacement.get(p); // Character on team 2

                    // X and Y values that will be updated to show character movement
                    double t1Cx = t1C.x;
                    double t1Cy = t1C.y;
                    double t2Cx = t2C.x;
                    double t2Cy = t2C.y;

                    if (t1Cx == t2Cx && t1Cy == t2Cy) { // Checks if two characters on opposing teams are on the same cell
                        Placement winner = fight(lobbyId, t1C, t2C);

                        // Removes loser of fight from their alive list
                        if (winner != t2C) {
                            alive1.remove(t1C);
                        }
                        else {
                            alive2.remove(t2C);
                        }
                    }
                    else {
                        double dist = distanceBetweenUsers(t1C.x, t1C.y, t2C.x, t2C.y);
                        double dTTt1C = dist / 2; // Distance character 1 must travel
                        double dTTt2C = dist - dTTt1C; // Distance character 2 must travel
                        double[] meet = meetingPoint(t1C.x, t1C.y, t2C.x, t2C.y); // Calculates where the characters will meet
                        double mx = meet[0];
                        double my = meet[1];

                        double timeAms = (dTTt1C / SPEED_TILES_PER_SECOND) * 1000.0;
                        double timeBms = (dTTt2C / SPEED_TILES_PER_SECOND) * 1000.0;

                        t1C.setX(mx);
                        t1C.setY(my);
                        t2C.setX(mx);
                        t2C.setY(my);

                        broadcastToLobby(lobbyId, new JSONObject()
                                .put("type", "direction")
                                .put("characterId", t1C.characterId)
                                .put("xcoord", t1C.x)
                                .put("ycoord", t1C.y)
                                .put("time", timeAms)
                                .toString());
                        broadcastToLobby(lobbyId, new JSONObject()
                                .put("type", "direction")
                                .put("characterId", t2C.characterId)
                                .put("xcoord", t2C.x)
                                .put("ycoord", t2C.y)
                                .put("time", timeBms)
                                .toString());

                        Placement winner = fight(lobbyId, t1C, t2C);
                        lastStanding = winner.characterId;
                        if (winner != t2C) {
                            alive1.remove(t1C);
                        }
                        else {
                            alive2.remove(t2C);
                        }
                    }
                }
            }

            // Who won the round
            if (alive1.isEmpty()) {
                winnerTeam = 2;
            } else {
                winnerTeam = 1;
            }

            // Clear the battleField
            synchronized (lobbyTeamPlacements) { lobbyTeamPlacements.remove(lobbyId); }
            placementVsPlacement.clear();
        }

        // Send teams win/loss message whether they won or lost the round
        String wonMsg = new JSONObject()
                .put("type", "roundWin")
                .put("characterId", lastStanding).toString();
        String lossMsg = new JSONObject()
                .put("type", "roundLoss")
                .put("characterId", lastStanding).toString();
        broadcastToLobbyTeam(lobbyId, winnerTeam, wonMsg);
        broadcastToLobbyTeam(lobbyId, 3 - winnerTeam, lossMsg);

        int[] score;
        synchronized (lobbyMatchScore) {
            score = lobbyMatchScore.get(lobbyId);
            if (score == null) {
                score = new int[] { 0, 0 };
                lobbyMatchScore.put(lobbyId, score);
            }

            if (winnerTeam == 1) {
                score[0]++;
            } else {
                score[1]++;
            }
        }

        boolean gameOver;
        int gameWinner;
        synchronized (lobbyMatchScore) {

            // Checks if a team has won the game (score[0] is team 1 and score[1] is team 2)
            if (score[0] >= 4 || score[1] >= 4) {
                gameOver = true;
            } else {
                gameOver = false;
            }

            // Sets the team with 4 round wins to the gameWinner
            if (score[0] >= 4) {
                gameWinner = 1;
            } else if (score[1] >= 4) {
                gameWinner = 2;
            } else {
                gameWinner = -1;
            }
        }

        // Send teams win/loss message whether they won or lost the game
        if (gameOver) {
            String gameWinMsg = new JSONObject().put("type", "gameWin")
                                                .put("characterId", lastStanding).toString();
            String gameLossMsg = new JSONObject().put("type", "gameLoss")
                                                 .put("characterId", lastStanding).toString();

            broadcastToLobbyTeam(lobbyId, gameWinner, gameWinMsg);
            broadcastToLobbyTeam(lobbyId,3 - gameWinner, gameLossMsg);

            synchronized (lobbyMatchScore) { lobbyMatchScore.remove(lobbyId); }
            synchronized (lobbyReadyUsers) { lobbyReadyUsers.remove(lobbyId); }
            synchronized (lobbyTeamPlacements) { lobbyTeamPlacements.remove(lobbyId); }
        }
    }
}
