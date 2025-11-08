import java.util.*;

public class Battle {
    // ===== Attributes =====
    private Player player;
    private Enemy enemy;
    private Scanner scanner;
    private boolean passive = true;
    private int turn = 0;

    // ===== Constructor =====
    public Battle(Player player, Enemy enemy) {
        this.player = player;
        this.enemy = enemy;
        this.scanner = new Scanner(System.in);
    }

    // ===== Main Battle Loop =====
    public void start() {
        System.out.println("\n--- A wild " + enemy.getName() + " appears! ---");
        
        player.resetAllCooldowns();
        enemy.resetAllCooldowns();
        player.resetHealth();
        if (passive) {
            passive = false;
        }

        while (player.isAlive() && enemy.isAlive()) {
            // Update buffs, invisibility, cooldowns, and damage/heal over time ticks
            player.updateBuffs();
            player.reduceCooldowns();
            if (!player.isAlive()) {
                break;
            }
            player.applyRegen();
            player.applyPassiveStart(enemy);

            enemy.updateBuffs();
            enemy.reduceCooldowns();
             if (!enemy.isAlive()) {
                break;
             }
             System.out.println(" ");
             
            // update turn order
            turn += 1;
            System.out.println("===== Turn " + turn + " =====");
            
            // Display stats
            player.displayStats();
            System.out.println();
            enemy.displayStats();

            // Player's turn
            player.applyStatus();
            player.cleanupStatuses();
            if (player.isFrozen() || player.isStunned()) {
                handlePlayerSkipTurn();
            } else if (enemy.isInvisible()) {
                handleInvisibleEnemy();
            } else {
                handlePlayerAction();
            }
            
            if (player.hasExtraTurn()) {
                handlePlayerAction();
            }

            // Enemy's turn if still alive
            enemy.applyStatus();
            enemy.cleanupStatuses();
            if (enemy.isAlive()) {
                if (enemy.isFrozen() || enemy.isStunned()) {
                    handleEnemySkipTurn();
                } else if (player.isInvisible()) {
                    handleInvisiblePlayer();
                } else {
                    enemy.useSkill(player);
                }
            }

        }

        // End of battle result
        if (player.isAlive()) {
            System.out.println("You defeated the " + enemy.getName() + "!");
            player.gainXP(enemy.getXpReward());
        }
    }

    // ===== Player Turn Handling =====
    private void handlePlayerSkipTurn() {
        if(player.isFrozen()){
            System.out.println(player.name + " is frozen, their turn is skipped");
            player.takeDamage(8, null);
            System.out.println(" ");
        } else if(player.isStunned()){
            System.out.println(player.name + " is stunned, their turn is skipped");
            System.out.println(" ");
        }
        enemy.useSkill(player);
    }
    
    private void handleInvisibleEnemy() {
        System.out.println(enemy.name + " is invisible. " + player.name + " misses!");
        System.out.println("");
        enemy.useSkill(player);
    }

    private void handlePlayerAction() {
        System.out.println("\nChoose an action:");
        System.out.println("1. Normal Attack");
        System.out.println("2. Use Skill");

        int choice = scanner.nextInt();
        System.out.println("");

        if (choice == 1) {
            int dmg = player.attack;
            if (player.tempCritBoost > 0.0)
            {
                System.out.println("CRITICAL HIT");
                dmg *= 1.5;
                if (player.critBoostTurns == 0)
                {
                    dmg = player.attack;
                }
            }
            enemy.takeDamage(dmg, player);

        } else if (choice == 2) {
            List<Skills> skills = player.getSkills();
            for (int i = 0; i < skills.size(); i++) {
                Skills skill = skills.get(i);
                if (!skill.isReady()) {
                    System.out.println((i + 1) + ". " + skill.getName() + " (Cooldown: " + skill.currentCooldown() + ")");
                } else {
                    System.out.println((i + 1) + ". " + skill.getName());
                }
            }

            int skillChoice = scanner.nextInt() - 1;

            if (skillChoice >= 0 && skillChoice < skills.size()) {
                Skills selected = skills.get(skillChoice);
                if (!selected.isReady()) {
                    System.out.println("That skill is still on cooldown!");
                    System.out.println("");
                } else {
                    player.useSkill(skillChoice, enemy);
                    System.out.println("");
                }
            } else {
                System.out.println("Invalid skill choice");
            }
        }
    }

    // ===== Enemy Turn Handling =====
    private void handleEnemySkipTurn() {
        if(enemy.isFrozen()){
            System.out.println(enemy.name + " is frozen, their turn is skipped");
            enemy.takeDamage(8, null);
            System.out.println(" ");
        } else if(enemy.isStunned()){
            System.out.println(enemy.name + " is stunned, their turn is skipped");
            System.out.println(" ");
        }
    }
    
    private void handleInvisiblePlayer() {
        System.out.println(player.name + " is invisible. " + enemy.name + " misses!");
        System.out.println("");
    }
}
