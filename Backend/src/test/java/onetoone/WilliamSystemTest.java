package onetoone;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import onetoone.Services.Battles.Placement;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Stats.PersonStat;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.RoleRequest.RoleRequestRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit4.SpringRunner;

import onetoone.Controllers.PersonController;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@RunWith(SpringRunner.class)
public class WilliamSystemTest {

    @LocalServerPort
    int port;

    @Before
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @Autowired
    private PersonController personController;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PersonRepository personRepository;

    @Test
    public void personsEndpoint() {
        get("/Persons")
                .then()
                .statusCode(200);
    }

    @Test
    public void personEndpointTest() {

        String username = "personTester";
        String email = "test6@gmail.com";
        String password = "123";

        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"emailId\":\"" + email + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json =
                get("/Persons")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personID = json.getInt("find { it.username == 'personTester' }.id");

        Assert.assertNotNull("personTester not found in /Persons", personID);

        get("/Persons/" + personID)
                .then()
                .statusCode(200);

        get("/Persons/getId/" + username)
                .then()
                .statusCode(200)
                .body("message", equalTo("success"));

        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"emailId\":\"" + email + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/Persons/login")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .body(containsString("Login successful"));

        delete("/Persons/" + personID + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    @Test
    public void addCardToBattleDeckTest() {

        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"battleDeckTester\",\"emailId\":\"test@gmail.com\",\"password\":\"123\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json =
                get("/Persons")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personID = json.getInt("find { it.username == 'battleDeckTester' }.id");

        Assert.assertNotNull("battleDeckTester not found in /Persons", personID);

        get("/Persons/" + personID)
                .then()
                .statusCode(200);

        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"TestCard\",\"attack\":1,\"defense\":1,\"health\":1,\"pictureUrl\":\"testurl\",\"battlePictureUrl\":\"testurl\"}")
                .when()
                .post("/Cards")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json1 =
                get("/Cards")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer cardID = json1.getInt("find { it.name == 'TestCard' }.cardId");

        Assert.assertNotNull("TestCard not found in /Cards", cardID);

        get("/Cards/" + cardID)
                .then()
                .statusCode(200);

        given()
                .contentType(ContentType.JSON)
                .body("{\"cardId\":" + cardID + "}")
                .when()
                .post("/PersonCards/" + personID + "/Add")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json2 =
                get("/PersonCards/" + personID)
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personCardID = json2.getInt("find { it.card_Id == " + cardID + " }.card_Id");

        Assert.assertNotNull("TestCard not found in /PersonCards", personCardID);

        given()
                .when()
                .post("/BattleDeck/" + personID + "/" + cardID + "/Add")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json3 =
                get("/BattleDeck/" + personID)
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer BattleDeckCardID = json3.getInt("find { it.card_Id == " + cardID + " }.card_Id");

        Assert.assertNotNull("TestCard not found in /BattleDeck", BattleDeckCardID);

        delete("/BattleDeck/" + personID + "/" + cardID + "/remove")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/PersonCards/" + personID + "/" + cardID + "/remove")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/Persons/" + personID + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/Cards/" + cardID)
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    @Test
    public void setupLobbyAndStartTest() {
        List<Integer> peopleIDs = new ArrayList<Integer>();
        for (int i = 0; i < 4; i++) {

            String username = "LobbyTester" + i;

            given()
                    .contentType(ContentType.JSON)
                    .body("{\"username\":\"" + username + "\",\"emailId\":\"test" + i + "@gmail.com\",\"password\":\"123\"}")
                    .when()
                    .post("/Persons/Signup")
                    .then()
                    .statusCode(anyOf(is(200), is(201)));

            JsonPath json =
                    get("/Persons")
                            .then()
                            .statusCode(200)
                            .extract()
                            .jsonPath();

            Integer personID = json.getInt("find { it.username == '" + username + "' }.id");

            Assert.assertNotNull(username + " not found in /Persons", personID);

            peopleIDs.add(personID);
        }

        JsonPath json =
                given()
                        .when()
                        .post("/lobbies/create/" + peopleIDs.get(0))
                        .then()
                        .statusCode(anyOf(is(200), is(201)))
                        .extract()
                        .jsonPath();

        String lobbyCode = json.getString("lobbyCode");

        given()
                .when()
                .post("/lobbies/" + lobbyCode + "/ready/" + peopleIDs.get(0))
                .then()
                .statusCode(anyOf(is(200), is(201)));

        for (int i = 1; i < 4; i++) {
            given()
                    .when()
                    .post("/lobbies/join/" + peopleIDs.get(i) + "/" + lobbyCode)
                    .then()
                    .statusCode(anyOf(is(200), is(201)));

            given()
                    .when()
                    .post("/lobbies/" + lobbyCode + "/ready/" + peopleIDs.get(i))
                    .then()
                    .statusCode(anyOf(is(200), is(201)));
        }

        JsonPath json1 =
                get("/lobbies/" + lobbyCode)
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Boolean isGameStarted = json1.getBoolean("gameStarted");

        Assert.assertTrue("Game did not start when all 4 players were ready", isGameStarted);

        for (int i = 0; i < 4; i++) {
            delete("/Persons/" + peopleIDs.get(i) + "/delete")
                    .then()
                    .statusCode(anyOf(is(200), is(204), is(404)));
        }
        delete("/lobbies/delete/" + lobbyCode)
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

    }

    @Test
    public void lobbyNotActiveWhenHostLeavesTest() {
        String username = "LobbyHostTester";

        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"LobbyHostTester\",\"emailId\":\"test5@gmail.com\",\"password\":\"123\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json =
                get("/Persons")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personID = json.getInt("find { it.username == '" + username + "' }.id");

        Assert.assertNotNull(username + " not found in /Persons", personID);

        JsonPath json1 =
                given()
                        .when()
                        .post("/lobbies/create/" + personID)
                        .then()
                        .statusCode(anyOf(is(200), is(201)))
                        .extract()
                        .jsonPath();

        String lobbyCode = json1.getString("lobbyCode");

        Assert.assertNotNull("lobbyCode was null from /lobbies/create", lobbyCode);

        given()
            .when()
            .delete("/lobbies/" + lobbyCode + "/leave/" + personID)
            .then()
            .statusCode(200)
            .body("message", equalTo("Host left, lobby closed"));

        JsonPath json3 =
                get("/lobbies/" + lobbyCode)
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Boolean active = json3.getBoolean("active");

        Assert.assertFalse("Lobby should be inactive after host leaves", active);

        delete("/Persons/" + personID + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/lobbies/delete/" + lobbyCode)
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }
    @Test
    public void bansEndpointTest() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"BansTester\",\"emailId\":\"test6@gmail.com\",\"password\":\"123\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json =
                get("/Persons")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personID = json.getInt("find { it.username == 'BansTester' }.id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"reason\":\"He's just banned\"}")
                .when()
                .post("/Bans/BansTester/" + personID)
                .then()
                .statusCode(anyOf(is(200), is(201)));

        get("/Bans")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath();

        get("/Bans/BansTester")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath();

        delete("/Bans/BansTester")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/Persons/" + personID + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    @Test
    public void personEndpointFriendsTest() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"FriendsTester1\",\"emailId\":\"test7@gmail.com\",\"password\":\"123\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"FriendsTester2\",\"emailId\":\"test8@gmail.com\",\"password\":\"123\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json =
                get("/Persons")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personID1 = json.getInt("find { it.username == 'FriendsTester1' }.id");
        Integer personID2 = json.getInt("find { it.username == 'FriendsTester2' }.id");

        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/Persons/" + personID1 + "/" + personID2 + "/friend")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json1 =
                get("/Persons/" + personID1 + "/friends")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        List<Integer> friends = json1.getList("", Integer.class);
        Assert.assertTrue(friends.contains(personID2));

        delete("/Persons/" + personID1 + "/" + personID2 + "/unfriend")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/Persons/" + personID1 + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        delete("/Persons/" + personID2 + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    @Test
    public void personStatsEndpointTest() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"personStatTester\",\"emailId\":\"test9@gmail.com\",\"password\":\"123\"}")
                .when()
                .post("/Persons/Signup")
                .then()
                .statusCode(anyOf(is(200), is(201)));

        JsonPath json =
                get("/Persons")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath();

        Integer personID = json.getInt("find { it.username == 'personStatTester' }.id");
        Assert.assertNotNull("personID is null – person not found", personID);


        get("/PersonStats")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath();

        get("/PersonStat/" + personID)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath();

        delete("/PersonStat/" + personID)
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));

        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/PersonStat/" + personID)
                .then()
                .statusCode(anyOf(is(200), is(201)));

        get("/PersonStat/" + personID)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath();

        given()
                .contentType(ContentType.JSON)
                .body("{\"level\":\"5\",\"gamesPlayed\":\"5\",\"gamesWon\":\"5\"}")
                .when()
                .put("/PersonStat/" + personID)
                .then()
                .statusCode(anyOf(is(200), is(201)));

        delete("/Persons/" + personID + "/delete")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    @Test
    public void placementTest() {
        Placement p = new Placement(1, "Will", 42, 10.5, 20.5, 7);

        p.setX(5.5);
        p.setY(3.2);

        Assert.assertEquals(5.5, p.x, 0.000001);
        Assert.assertEquals(3.2, p.y,  0.000001);

        String s = p.toString();

        Assert.assertTrue(s.contains("team=1"));
        Assert.assertTrue(s.contains("user='Will'"));
        Assert.assertTrue(s.contains("cardId=42"));
        Assert.assertTrue(s.contains("x=5.5"));
        Assert.assertTrue(s.contains("y=3.2"));
        Assert.assertTrue(s.contains("characterId=7"));
    }

    @Test
    public void personCardTest() {
        Person person = new Person("PCTest", "PCTest@gmail.com", passwordEncoder.encode("123"));
        Cards card = new Cards("name", 3, 3, 3,  "pictureUrl", "battlePictureUrl");
        PersonCard personCard = new PersonCard(card, person);

        Assert.assertNotNull(personCard.getId());

        card.setCardId(3);
        personCard.setId(4);
        Assert.assertEquals(4, personCard.getId());

        Assert.assertEquals(3, personCard.getCard_Id());

        personCard.setCard_Id(4);
        Assert.assertEquals(4, personCard.getCard_Id());

        Assert.assertEquals(false, personCard.isInBattleDeck());

        personCard.setInBattleDeck(true);
        Assert.assertEquals(true, personCard.isInBattleDeck());

        Assert.assertEquals(person.getId(), personCard.getPersonId());

        personCard.setPersonId(2);
        Assert.assertEquals(2, personCard.getPersonId());

    }

    @Test
    public void personStatTest() {
        Person person = new Person("personStatTest", "personStatTest@gmail.com", passwordEncoder.encode("123"));
        PersonStat personStat = new PersonStat(person);

        Assert.assertNotNull(personStat.getId());

        personStat.setId(4);
        Assert.assertEquals(4, personStat.getId());

        Assert.assertEquals(0, personStat.getLevel());

        personStat.setlevel(1);
        Assert.assertEquals(1, personStat.getLevel());

        Assert.assertEquals(0, personStat.getGamesPlayed());

        personStat.setGamesPlayed(1);
        Assert.assertEquals(1, personStat.getGamesPlayed());

        Assert.assertEquals(0, personStat.getGamesWon());

        personStat.setGamesWon(1);
        Assert.assertEquals(1, personStat.getGamesWon());



    }

    @Test
    public void personTest() {
        Person person = new Person("personTest", "personTest@gmail.com", passwordEncoder.encode("123"));

        Assert.assertNotNull(person.getId());

        person.setId(4);
        Assert.assertEquals(4, person.getId());

        Assert.assertEquals("personTest", person.getUsername());

        person.setUsername("personTest1");
        Assert.assertEquals("personTest1", person.getUsername());

        Assert.assertEquals("personTest@gmail.com", person.getEmailId());

        Assert.assertTrue(passwordEncoder.matches("123", person.getPassword()));

        person.setPassword(passwordEncoder.encode("124"));
        Assert.assertTrue(passwordEncoder.matches("124", person.getPassword()));
    }

    @Test
    public void personGetBattleDeckTest() {
        Person person = new Person("PGBDT", "PGBDT@gmail.com", passwordEncoder.encode("123"));
        Cards card1 = new Cards("name1", 3, 3, 3,  "pictureUrl", "battlePictureUrl");
        Cards card2 = new Cards("name2", 4, 4, 4,  "pictureUrl", "battlePictureUrl");
        Cards card3 = new Cards("name3", 5, 5, 5,  "pictureUrl", "battlePictureUrl");

        PersonCard c1 = new PersonCard(card1, person);
        c1.setInBattleDeck(false);

        PersonCard c2 = new PersonCard(card2, person);
        c2.setInBattleDeck(true);

        PersonCard c3 = new PersonCard(card3, person);
        c3.setInBattleDeck(true);

        person.getPersonCards().add(c1);
        person.getPersonCards().add(c2);
        person.getPersonCards().add(c3);

        List<PersonCard> battleDeck = person.getBattleDeck();

        Assert.assertEquals(2, battleDeck.size());
        Assert.assertTrue(battleDeck.contains(c2));
        Assert.assertTrue(battleDeck.contains(c3));
        Assert.assertFalse(battleDeck.contains(c1));
    }

    @Test
    public void personDisplayDeckTest() {
        Person person = new Person("PDDT", "PDDT@gmail.com", passwordEncoder.encode("123"));
        Cards card1 = new Cards("name1", 3, 3, 3,  "pictureUrl", "battlePictureUrl");
        Cards card2 = new Cards("name2", 4, 4, 4,  "pictureUrl", "battlePictureUrl");

        List<PersonCard> displayDeck = new ArrayList<>();
        displayDeck.add(new PersonCard(card1, person));
        displayDeck.add(new PersonCard(card2, person));

        person.setDisplayDeck(displayDeck);
        List<PersonCard> result = person.getDisplayDeck();

        Assert.assertEquals(2, result.size());
        Assert.assertEquals(displayDeck, result);
    }

    @Test
    public void personGetFriendsListTest() {
        Person person = new Person("PGFLT", "PGFLT@gmail.com", passwordEncoder.encode("123"));
        person.setId(1);

        boolean added = person.addFriend(2);

        Assert.assertTrue(added);
        Set<Integer> friends = person.getFriendsList();
        Assert.assertTrue(friends.contains(2));
        Assert.assertEquals(1, friends.size());
    }

}
