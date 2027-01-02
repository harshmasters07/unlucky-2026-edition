package com.unlucky.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector2;
import com.unlucky.Dice;
import com.unlucky.Finger;
import com.unlucky.HeadlessGame;
import com.unlucky.battle.Move;
import com.unlucky.entity.Player;
import com.unlucky.entity.enemy.Boss;
import com.unlucky.entity.enemy.Enemy;
import com.unlucky.entity.enemy.Normal;
import com.unlucky.main.Unlucky;
import com.unlucky.resource.Util;
import com.unlucky.screen.GameScreen;
import com.unlucky.ui.battleui.BattleEventHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

class BattleTest {

    private static final int MISS = 99;

    private Unlucky game;
    private GameScreen screen;
    private Player player;
    private Battle battle;
    private BattleEventHandler events;
    private Enemy enemy;

    @BeforeEach
    void startBattle(@TempDir Path saves) {
        game = HeadlessGame.start(saves);
        screen = game.gameScreen;
        screen.init(0, 0);
        game.setScreen(screen);
        player = game.player;
        player.setAccuracy(100);
        battle = screen.battle;
        events = screen.battleUIHandler.battleEventHandler;
        meet(new Normal("slime", new Vector2(), screen.gameMap.tileMap, game.rm, 1, 0, 2, 1 / 3f));
    }

    private void meet(Enemy next) {
        enemy = next;
        battle.begin(enemy);
        screen.battleUIHandler.engage(enemy);
    }

    private void playerAttacks(int damage) {
        battle.handleMove(new Move(0, "Jab", damage, damage));
    }

    private void enemyAttacks() {
        do {
            enemy.setAccuracy(100);
            battle.enemyTurn();
        } while (enemy.getPrevMoveUsed() == 3);
    }

    /** Ends the turn of one side, as a click on its last message does. */
    private void after(BattleEvent turn, BattleEvent next) {
        events.startDialog(new String[] {""}, turn, next);
        events.handleBattleEvent(next);
    }

    @Test
    void playersHealWeakensOnlyTheEnemysNextAttack() {
        battle.handleMove(new Move("Block", 1, 1, 100));
        playerAttacks(10); // the enemy missed in between
        assertEquals(10, battle.cumulativeDamage);
        enemyAttacks();
        assertEquals(0, player.stats.damageTaken);
    }

    @Test
    void enemysHealWeakensOnlyThePlayersNextAttack() {
        battle.enemyRed = 100;
        enemyAttacks(); // the player missed in between
        assertTrue(player.stats.damageTaken > 0);
        battle.enemyRed = 100;
        playerAttacks(10);
        assertEquals(0, battle.cumulativeDamage);
    }

    @Test
    void weakenedAttacksDoNotCarryOverToTheNextBattle() {
        battle.playerRed = battle.enemyRed = 100;
        battle.begin(enemy);
        playerAttacks(10);
        enemyAttacks();
        assertEquals(10, battle.cumulativeDamage);
        assertTrue(player.stats.damageTaken > 0);
    }

    @Test
    void hitThatJustBreaksTheShieldIsNotRepeated() {
        int hp = player.getHp();
        player.setShield(10);
        player.hit(10);
        player.applyDamage();
        player.applyDamage(); // the enemy's next move misses
        assertEquals(hp, player.getHp());
    }

    @Test
    void distractStillWorksAfterAFailedRun() {
        events.endDialog(); // the enemy has introduced itself
        after(BattleEvent.NONE, BattleEvent.PLAYER_TURN);
        events.endDialog();
        battle.buffs[Util.DISTRACT] = true;
        Finger finger = new Finger(screen.battleUIHandler.getStage());
        Dice.rolling(() -> finger.tap("Run"), MISS);
        assertTrue(finger.texts().contains("cannot run again"), "Run was not pressed");
        assertTrue(enemy.getAccuracy() <= Util.ENEMY_MAX_ACCURACY - Util.P_DISTRACT, "accuracy " + enemy.getAccuracy());
    }

    @Test
    void slimeKingRevivesAsOftenAsItsDescriptionSays() {
        Boss king = new Boss("slime king", 0, new Vector2(), screen.gameMap.tileMap, game.rm, 1, 6, 2, 1 / 3f);
        meet(king);
        int revivals = -1;
        do {
            revivals++;
            king.hit(king.getHp());
            after(BattleEvent.PLAYER_TURN, BattleEvent.ENEMY_TURN);
        } while (!king.isDead());
        assertTrue(king.getPassiveDescription().contains("up to " + revivals + " times"), revivals + " revivals");
    }

    @Test
    void deathInBattleCountsOnce() {
        player.hit(player.getHp());
        Dice.rolling(() -> after(BattleEvent.ENEMY_TURN, BattleEvent.PLAYER_TURN), MISS);
        assertEquals(1, player.stats.numDeaths);
    }

    @Test
    void deathFromATileCountsOnce() {
        player.setHp(0);
        screen.dialog.handleEvent(EventState.MOVING);
        assertEquals(1, player.stats.numDeaths);
    }

    @Test
    void levelUpScreenEndsOnTheNewStats() {
        for (int i = 0; i < 5; i++) player.levelUp(0);
        screen.levelUp.start();
        Finger finger = new Finger(screen.levelUp.getStage());
        Vector2 anywhere = new Vector2(100, 60);
        finger.tap(anywhere); // count up
        finger.tap(anywhere); // skip to the end
        assertEquals(0, player.getHpIncrease(), "level-up not applied");
        List<String> texts = finger.texts();
        assertEquals(String.valueOf(player.getMaxExp()), texts.get(texts.indexOf("MAX EXP:") + 1));
        assertEquals(String.valueOf(player.getMaxHp()), texts.get(texts.indexOf("MAX HP:") + 1));
    }
}
