package fr.dianox.hawn.utility;

import org.bukkit.entity.Player;

import fr.dianox.hawn.Main;
import fr.dianox.hawn.SQL;
import fr.dianox.hawn.utility.config.configs.events.OnJoinConfig;

public class PlayerOptionSQLClass {

    /**
     * With MySQL (since 1.5.7): the options of the player, maybe changed on another server of the network, are copied
     * into their file when they join, before anything reads them. Every change already writes both.
     */
    public static void syncFromMySQL(Player p) {
        String uuid = p.getUniqueId().toString();

        syncBoolean(uuid, "player_speed", "Activate", true);
        syncInt(uuid, "player_speed", "value");
        syncBoolean(uuid, "player_fly_speed", "Activate", true);
        syncInt(uuid, "player_fly_speed", "value");
        syncBoolean(uuid, "player_option_fly", "Activate", false);
        syncBoolean(uuid, "player_option_doublejump", "Activate", false);
        syncBoolean(uuid, "player_option_jumpboost", "Activate", false);
        syncBoolean(uuid, "player_option_autobc", "Activate", false);
        syncBoolean(uuid, "player_option_keep_sb", "Activate", false);
        String scoreboard = SQL.cachedValue("player_option_keep_sb", "Scoreboard", uuid);
        if (scoreboard != null) {
            ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", scoreboard);
        }
        syncBoolean(uuid, "player_vanish", "vanished", false);
        syncInt(uuid, "player_gamemode", "gamemode_state");
        syncInt(uuid, "player_option_number_connections", "number");
        // The language chosen in the language menu (since 1.6)
        Lang.syncFromMySQL(uuid);

        // Since 1.8.0: the kills and deaths of the PvP mode, the cosmetics chosen
        syncInt(uuid, "player_pvp", "Kills");
        syncInt(uuid, "player_pvp", "Deaths");
        String cosmetics = SQL.cachedValue("player_cosmetics", "Choices", uuid);
        if (cosmetics != null) {
            ConfigPlayerGet.writeString(uuid, "player_cosmetics.Choices", cosmetics);
        }

        // Since 1.8.1: the time and the weather chosen, the players ignored
        syncText(uuid, "player_option_sky", "Sky_Time");
        syncText(uuid, "player_option_sky", "Weather");
        syncText(uuid, "player_ignore", "Players");
        // Since 1.9.0: the volume and the choice of the music
        syncText(uuid, "player_music", "Choices");
        syncText(uuid, "player_rules", "Accepted");

        // TRUE, FALSE or STAFF (the third state of the player visibility)
        String pv = SQL.cachedValue("player_option_pv", "Activate", uuid);
        if (pv != null) {
            ConfigPlayerGet.writeBoolean(uuid, "player_option_pv.Activate", !pv.equalsIgnoreCase("FALSE"));
            ConfigPlayerGet.writeString(uuid, "player_option_pv.Mode", PlayerVisibility.fromValue(pv).name());
        }
    }

    /**
     * Values of a player in their file (table.column) and, with MySQL, in the row of the table (since 1.8.0). With MySQL,
     * the file gets the values of the row at each join (syncFromMySQL): it can always be the one that is read.
     * @param columns the columns of the table, after player and player_UUID: "Kills INT, Deaths INT"
     * @param values  column, value, column, value...
     */
    public static void saveRow(Player p, String table, String columns, Object... values) {
        String uuid = p.getUniqueId().toString();
        for (int i = 0; i + 1 < values.length; i += 2) {
            String path = table + "." + values[i];
            if (values[i + 1] instanceof Integer) {
                ConfigPlayerGet.writeInt(uuid, path, (Integer) values[i + 1]);
            } else {
                ConfigPlayerGet.writeString(uuid, path, String.valueOf(values[i + 1]));
            }
        }

        if (Main.getInstance().getSql().useyamllistplayer) {
            return;
        }
        if (!SQL.tableExists(table)) {
            SQL.createTable(table, "player TEXT, player_UUID TEXT, " + columns);
        }
        if (SQL.exists("player_UUID", uuid, table)) {
            for (int i = 0; i + 1 < values.length; i += 2) {
                SQL.set(table, String.valueOf(values[i]), String.valueOf(values[i + 1]), "player_UUID", uuid);
            }
            SQL.set(table, "player", p.getName(), "player_UUID", uuid);
            return;
        }
        StringBuilder names = new StringBuilder("player, player_UUID");
        StringBuilder data = new StringBuilder(" '" + SQL.q(p.getName()) + "', '" + SQL.q(uuid) + "'");
        for (int i = 0; i + 1 < values.length; i += 2) {
            names.append(", ").append(values[i]);
            data.append(", '").append(SQL.q(values[i + 1])).append("'");
        }
        SQL.insertData(names.toString(), data.append(" ").toString(), table);
    }

    // onlyTrue: TRUE is on (the speeds), else anything but FALSE is on (as their Save methods write it)
    private static void syncBoolean(String uuid, String table, String column, boolean onlyTrue) {
        String value = SQL.cachedValue(table, column, uuid);
        if (value != null) {
            ConfigPlayerGet.writeBoolean(uuid, table + "." + column, onlyTrue ? value.equalsIgnoreCase("TRUE") : !value.equalsIgnoreCase("FALSE"));
        }
    }

    private static void syncText(String uuid, String table, String column) {
        String value = SQL.cachedValue(table, column, uuid);
        if (value != null) {
            ConfigPlayerGet.writeString(uuid, table + "." + column, value);
        }
    }

    private static void syncInt(String uuid, String table, String column) {
        String value = SQL.cachedValue(table, column, uuid);
        if (value != null) {
            try {
                ConfigPlayerGet.writeInt(uuid, table + "." + column, (int) Double.parseDouble(value.trim()));
            } catch (NumberFormatException ignored) {}
        }
    }

    /*
     * Player Option fly Speed
     */
    // > Save YAML/SQL
    public static void SaveSQLPOFlySpeed(Player p, String boolea, Integer value) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_fly_speed.Activate", boolea.equalsIgnoreCase("TRUE"));

        ConfigPlayerGet.writeInt(uuid, "player_fly_speed.value", value);

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (! SQL.tableExists("player_fly_speed")) {
                SQL.createTable("player_fly_speed", "player TEXT, player_UUID TEXT, value INT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_fly_speed")) {
                SQL.set("player_fly_speed", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_fly_speed", "value", "" + value + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_fly_speed", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, value, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "', '" + SQL.q(boolea) + "' ", "player_fly_speed");
            }
        }
    }

    public static String GetSQLPOFlySpeed(Player p, String method) {
        String value = "";
        String uuid = p.getUniqueId().toString();

        if (!ConfigPlayerGet.getFile(uuid).isSet("player_fly_speed.Activate")) {
            ConfigPlayerGet.writeBoolean(uuid, "player_fly_speed.Activate", false);
            ConfigPlayerGet.writeInt(uuid, "player_fly_speed.value", OnJoinConfig.getConfig().getInt("Speed.Value"));
        }

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (method.equalsIgnoreCase("VALUE")) {
                value = String.valueOf(ConfigPlayerGet.getFile(uuid).getInt("player_fly_speed.value"));
            } else if (method.equalsIgnoreCase("ACTIVATE")) {
                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_fly_speed.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }
            }
        } else {
            if (!SQL.tableExists("player_fly_speed")) {
                SQL.createTable("player_fly_speed", "player TEXT, player_UUID TEXT, value INT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_fly_speed")) {
                SQL.set("player_fly_speed", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
                if (method.equalsIgnoreCase("VALUE")) {
                    value = String.valueOf(SQL.getInfoInt("player_fly_speed", "value", "" + p.getUniqueId() + ""));
                } else if (method.equalsIgnoreCase("ACTIVATE")) {
                    value = String.valueOf(SQL.getInfoString("player_fly_speed", "Activate", "" + p.getUniqueId() + ""));
                }
            } else {
                if (method.equalsIgnoreCase("VALUE")) {
                    String getac;
                    Integer getva = ConfigPlayerGet.getFile(uuid).getInt("player_fly_speed.value");

                    if (ConfigPlayerGet.getFile(uuid).getBoolean("player_fly_speed.Activate")) {
                        getac = "TRUE";
                    } else {
                        getac = "FALSE";
                    }

                    SQL.insertData("player, player_UUID, value, Activate",
                        " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(getva) + "', '" + SQL.q(getac) + "' ", "player_fly_speed");

                    value = String.valueOf(getva);
                } else if (method.equalsIgnoreCase("ACTIVATE")) {
                    String getac;
                    int getva = ConfigPlayerGet.getFile(uuid).getInt("player_fly_speed.value");

                    if (ConfigPlayerGet.getFile(uuid).getBoolean("player_fly_speed.Activate")) {
                        getac = "TRUE";
                    } else {
                        getac = "FALSE";
                    }

                    SQL.insertData("player, player_UUID, value, Activate",
                        " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(getva) + "', '" + SQL.q(getac) + "' ", "player_fly_speed");

                    value = getac;
                }
            }
        }

        return value;
    }
    
    /*
     * Player Option Speed
     */
    // > Save YAML/SQL
    public static void SaveSQLPOSpeed(Player p, String boolea, Integer value) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_speed.Activate", boolea.equalsIgnoreCase("TRUE"));

        ConfigPlayerGet.writeInt(uuid, "player_speed.value", value);

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (! SQL.tableExists("player_speed")) {
                SQL.createTable("player_speed", "player TEXT, player_UUID TEXT, value INT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_speed")) {
                SQL.set("player_speed", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_speed", "value", "" + value + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_speed", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, value, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "', '" + SQL.q(boolea) + "' ", "player_speed");
            }
        }
    }

    public static String GetSQLPOSpeed(Player p, String method) {
        String value = "";
        String uuid = p.getUniqueId().toString();

        if (!ConfigPlayerGet.getFile(uuid).isSet("player_speed.Activate")) {
            ConfigPlayerGet.writeBoolean(uuid, "player_speed.Activate", false);
            ConfigPlayerGet.writeInt(uuid, "player_speed.value", OnJoinConfig.getConfig().getInt("Speed.Value"));
        }

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (method.equalsIgnoreCase("VALUE")) {
                value = String.valueOf(ConfigPlayerGet.getFile(uuid).getInt("player_speed.value"));
            } else if (method.equalsIgnoreCase("ACTIVATE")) {
                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_speed.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }
            }
        } else {
            if (!SQL.tableExists("player_speed")) {
                SQL.createTable("player_speed", "player TEXT, player_UUID TEXT, value INT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_speed")) {
                SQL.set("player_speed", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
                if (method.equalsIgnoreCase("VALUE")) {
                    value = String.valueOf(SQL.getInfoInt("player_speed", "value", "" + p.getUniqueId() + ""));
                } else if (method.equalsIgnoreCase("ACTIVATE")) {
                    value = String.valueOf(SQL.getInfoString("player_speed", "Activate", "" + p.getUniqueId() + ""));
                }
            } else {
                if (method.equalsIgnoreCase("VALUE")) {
                    String getac;
                    Integer getva = ConfigPlayerGet.getFile(uuid).getInt("player_speed.value");

                    if (ConfigPlayerGet.getFile(uuid).getBoolean("player_speed.Activate")) {
                        getac = "TRUE";
                    } else {
                        getac = "FALSE";
                    }

                    SQL.insertData("player, player_UUID, value, Activate",
                        " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(getva) + "', '" + SQL.q(getac) + "' ", "player_speed");

                    value = String.valueOf(getva);
                } else if (method.equalsIgnoreCase("ACTIVATE")) {
                    String getac;
                    int getva = ConfigPlayerGet.getFile(uuid).getInt("player_speed.value");

                    if (ConfigPlayerGet.getFile(uuid).getBoolean("player_speed.Activate")) {
                        getac = "TRUE";
                    } else {
                        getac = "FALSE";
                    }

                    SQL.insertData("player, player_UUID, value, Activate",
                        " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(getva) + "', '" + SQL.q(getac) + "' ", "player_speed");

                    value = getac;
                }
            }
        }

        return value;
    }

    /*
     * Player Option Jumpboost
     */
    // > Save YAML/SQL
    public static void SaveSQLPOJumpBoost(Player p, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_option_jumpboost.Activate", ! boolea.equalsIgnoreCase("FALSE"));

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_jumpboost")) {
                SQL.createTable("player_option_jumpboost", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_jumpboost")) {
                SQL.set("player_option_jumpboost", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_jumpboost", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "' ", "player_option_jumpboost");
            }
        }
    }

    // > Get the actual value
    public static String GetSQLPOJumpBoost(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_jumpboost.Activate")) {
                ConfigPlayerGet.writeBoolean(uuid, "player_option_jumpboost.Activate", false);
            }

            if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_jumpboost.Activate")) {
                value = "TRUE";
            } else {
                value = "FALSE";
            }
        } else {
            if (!SQL.tableExists("player_option_jumpboost")) {
                SQL.createTable("player_option_jumpboost", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_jumpboost")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_jumpboost.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_jumpboost.Activate", false);
                }

                value = String.valueOf(SQL.getInfoString("player_option_jumpboost", "Activate", "" + p.getUniqueId() + ""));
                SQL.set("player_option_jumpboost", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_jumpboost.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_jumpboost.Activate", false);
                }

                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_jumpboost.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }

                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_option_jumpboost");
            }
        }

        return value;
    }

    /*
     * Player option, keep scoreboard
     */
    public static String getYmlaMysqlsb(Player p, String option) {
        String value = "";
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (option.equalsIgnoreCase("scoreboard")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_keep_sb.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_keep_sb.Activate", false);
                    ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", null);
                }

                value = ConfigPlayerGet.getFile(uuid).getString("player_option_keep_sb.Scoreboard");
            } else if (option.equalsIgnoreCase("keepsb")) {

                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_keep_sb.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_keep_sb.Activate", false);
                    ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", null);
                }

                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_keep_sb.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }
            }
        } else {
            if (!SQL.tableExists("player_option_keep_sb")) {
                SQL.createTable("player_option_keep_sb", "player TEXT, player_UUID TEXT, Activate TEXT, Scoreboard TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_keep_sb")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_keep_sb.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_keep_sb.Activate", false);
                    ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", null);
                }

                if (option.equalsIgnoreCase("scoreboard")) {
                    value = String.valueOf(SQL.getInfoString("player_option_keep_sb", "Scoreboard", "" + p.getUniqueId() + ""));
                } else if (option.equalsIgnoreCase("keepsb")) {
                    value = String.valueOf(SQL.getInfoString("player_option_keep_sb", "Activate", "" + p.getUniqueId() + ""));
                }
                SQL.set("player_option_keep_sb", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (option.equalsIgnoreCase("scoreboard")) {
                    if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_keep_sb.Activate")) {
                        ConfigPlayerGet.writeBoolean(uuid, "player_option_keep_sb.Activate", false);
                        ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", null);
                    }

                    if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_keep_sb.Activate")) {
                        SQL.insertData("player, player_UUID, Activate, Scoreboard",
                            " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', 'TRUE', '" + ConfigPlayerGet.getFile(uuid).getString("player_option_keep_sb.Scoreboard") + "' ", "player_option_keep_sb");
                    } else {
                        SQL.insertData("player, player_UUID, Activate, Scoreboard",
                            " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', 'FALSE', '" + ConfigPlayerGet.getFile(uuid).getString("player_option_keep_sb.Scoreboard") + "' ", "player_option_keep_sb");
                    }

                    value = ConfigPlayerGet.getFile(uuid).getString("player_option_keep_sb.Scoreboard");
                } else if (option.equalsIgnoreCase("keepsb")) {
                    if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_keep_sb.Activate")) {
                        ConfigPlayerGet.writeBoolean(uuid, "player_option_keep_sb.Activate", false);
                        ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", null);
                    }

                    if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_keep_sb.Activate")) {
                        value = "TRUE";
                    } else {
                        value = "FALSE";
                    }

                    SQL.insertData("player, player_UUID, Activate, Scoreboard",
                        " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "', '" + ConfigPlayerGet.getFile(uuid).getString("player_option_keep_sb.Scoreboard") + "' ", "player_option_keep_sb");
                }
            }
        }

        return value;
    }

    public static void saveSBmysqlyaml(Player p, String sb, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_option_keep_sb.Activate", ! boolea.equalsIgnoreCase("FALSE"));

        ConfigPlayerGet.writeString(uuid, "player_option_keep_sb.Scoreboard", sb);

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_keep_sb")) {
                SQL.createTable("player_option_keep_sb", "player TEXT, player_UUID TEXT, Activate TEXT, Scoreboard TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_keep_sb")) {
                SQL.set("player_option_keep_sb", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_keep_sb", "Scoreboard", "" + sb + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_keep_sb", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, Activate, Scoreboard",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "', '" + SQL.q(sb) + "' ", "player_option_keep_sb");
            }
        }
    }

    /*
     * Fly option
     */
    // > Save YAML/SQL
    public static void SaveSQLPOFly(Player p, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_option_fly.Activate", ! boolea.equalsIgnoreCase("FALSE"));

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_fly")) {
                SQL.createTable("player_option_fly", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_fly")) {
                SQL.set("player_option_fly", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_fly", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "' ", "player_option_fly");
            }
        }
    }

    // > Get the actual value
    public static String GetSQLPOFly(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_fly.Activate")) {
                ConfigPlayerGet.writeBoolean(uuid, "player_option_fly.Activate", false);
            }

            if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_fly.Activate")) {
                value = "TRUE";
            } else {
                value = "FALSE";
            }
        } else {
            if (!SQL.tableExists("player_option_fly")) {
                SQL.createTable("player_option_fly", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_fly")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_fly.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_fly.Activate", false);
                }

                value = String.valueOf(SQL.getInfoString("player_option_fly", "Activate", "" + p.getUniqueId() + ""));
                SQL.set("player_option_fly", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_fly.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_fly.Activate", false);
                }

                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_fly.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }

                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_option_fly");
            }
        }

        return value;
    }

    /*
     * DoubleJump option
     */
    // > Save YAML/SQL
    public static void SaveSQLPODoubleJump(Player p, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_option_doublejump.Activate", ! boolea.equalsIgnoreCase("FALSE"));

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_doublejump")) {
                SQL.createTable("player_option_doublejump", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_doublejump")) {
                SQL.set("player_option_doublejump", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_doublejump", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "' ", "player_option_doublejump");
            }
        }
    }

    // > Get the actual value
    public static String GetSQLPODoubleJump(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_doublejump.Activate")) {
                ConfigPlayerGet.writeBoolean(uuid, "player_option_doublejump.Activate", false);
            }

            if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_doublejump.Activate")) {
                value = "TRUE";
            } else {
                value = "FALSE";
            }
        } else {
            if (!SQL.tableExists("player_option_doublejump")) {
                SQL.createTable("player_option_doublejump", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_doublejump")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_doublejump.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_doublejump.Activate", false);
                }

                value = String.valueOf(SQL.getInfoString("player_option_doublejump", "Activate", "" + p.getUniqueId() + ""));
                SQL.set("player_option_doublejump", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_doublejump.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_doublejump.Activate", false);
                }

                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_doublejump.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }

                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_option_doublejump");
            }
        }

        return value;
    }

    /*
     * Player visibility
     */
    public static String getValueMysqlYaml(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_pv.Activate")) {
            ConfigPlayerGet.writeBoolean(uuid, "player_option_pv.Activate", PlayerVisibility.hides(p));
        }

        if (Main.getInstance().getSql().useyamllistplayer) {
            value = yamlValue(uuid);
        } else {
            if (!SQL.tableExists("player_option_pv")) {
                SQL.createTable("player_option_pv", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_pv")) {
                value = String.valueOf(SQL.getInfoString("player_option_pv", "Activate", "" + p.getUniqueId() + ""));
                SQL.set("player_option_pv", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                value = yamlValue(uuid);

                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_option_pv");
            }
        }

        return value;
    }

    // player_option_pv.Mode (1.4.9) is STAFF for the third state; Activate stays true or false for the older versions
    private static String yamlValue(String uuid) {
        if ("STAFF".equalsIgnoreCase(ConfigPlayerGet.getFile(uuid).getString("player_option_pv.Mode"))) {
            return "STAFF";
        }
        return ConfigPlayerGet.getFile(uuid).getBoolean("player_option_pv.Activate") ? "TRUE" : "FALSE";
    }

    public static void onMysqlYamlCJIChange(Player p, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_option_pv.Activate", ! boolea.equalsIgnoreCase("FALSE"));
        ConfigPlayerGet.writeString(uuid, "player_option_pv.Mode", PlayerVisibility.fromValue(boolea).name());

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_pv")) {
                SQL.createTable("player_option_pv", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_pv")) {
                SQL.set("player_option_pv", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_pv", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "' ", "player_option_pv");
            }
        }

    }

    /*
     * Vanish option
     */
    // > Save YAML/SQL
    public static void SaveSQLPOVanish(Player p, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_vanish.vanished", ! boolea.equalsIgnoreCase("FALSE"));

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_vanish")) {
                SQL.createTable("player_vanish", "player TEXT, player_UUID TEXT, vanished TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_vanish")) {
                SQL.set("player_vanish", "vanished", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_vanish", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, vanished",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "' ", "player_vanish");
            }
        }
    }

    // > Get the actual value
    public static String GetSQLPOVanish(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (!ConfigPlayerGet.getFile(uuid).isSet("player_vanish.vanished")) {
                ConfigPlayerGet.writeBoolean(uuid, "player_vanish.vanished", false);
            }

            if (ConfigPlayerGet.getFile(uuid).getBoolean("player_vanish.vanished")) {
                value = "TRUE";
            } else {
                value = "FALSE";
            }
        } else {
            if (!SQL.tableExists("player_vanish")) {
                SQL.createTable("player_vanish", "player TEXT, player_UUID TEXT, vanished TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_vanish")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_vanish.vanished")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_vanish.vanished", false);
                }

                value = String.valueOf(SQL.getInfoString("player_vanish", "vanished", "" + p.getUniqueId() + ""));
                SQL.set("player_vanish", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_vanish.vanished")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_vanish.vanished", false);
                }

                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_vanish.vanished")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }

                SQL.insertData("player, player_UUID, vanished",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_vanish");
            }
        }

        return value;
    }

    /*
     * Gamemode
     */
    // > Save the actual value
    public static void SaveSQLPOGamemode(Player p, Integer i) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeInt(uuid, "player_gamemode.gamemode_state", i);

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_gamemode")) {
                SQL.createTable("player_gamemode", "player TEXT, player_UUID TEXT, gamemode_state INT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_gamemode")) {
                SQL.set("player_gamemode", "gamemode_state", "" + i + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_gamemode", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, gamemode_state",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(i) + "' ", "player_gamemode");
            }
        }
    }

    // > Get the actual value
    public static String GetSQLPOGamemode(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (!ConfigPlayerGet.getFile(uuid).isSet("player_gamemode.gamemode_state")) {
            ConfigPlayerGet.writeInt(uuid, "player_gamemode.gamemode_state", 1);
        }

        if (Main.getInstance().getSql().useyamllistplayer) {

            value = String.valueOf(ConfigPlayerGet.getFile(uuid).getInt("player_gamemode.gamemode_state"));

        } else {
            if (!SQL.tableExists("player_gamemode")) {
                SQL.createTable("player_gamemode", "player TEXT, player_UUID TEXT, gamemode_state INT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_gamemode")) {

                value = String.valueOf(SQL.getInfoInt("player_gamemode", "gamemode_state", "" + p.getUniqueId() + ""));
                SQL.set("player_gamemode", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {

                value = String.valueOf(ConfigPlayerGet.getFile(uuid).getInt("player_gamemode.gamemode_state"));
                SQL.insertData("player, player_UUID, gamemode_state",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_gamemode");
            }
        }

        return value;
    }
    
    /*
     * Player Option autobc
     */
    // > Save YAML/SQL
    public static void SaveSQLPOautobc(Player p, String boolea) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeBoolean(uuid, "player_option_autobc.Activate", ! boolea.equalsIgnoreCase("FALSE"));

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_autobc")) {
                SQL.createTable("player_option_autobc", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_autobc")) {
                SQL.set("player_option_autobc", "Activate", "" + boolea + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_autobc", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(boolea) + "' ", "player_option_autobc");
            }
        }
    }

    // > Get the actual value
    public static String GetSQLPOautobc(Player p) {
        String value;
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_autobc.Activate")) {
                ConfigPlayerGet.writeBoolean(uuid, "player_option_autobc.Activate", true);
            }

            if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_autobc.Activate")) {
                value = "TRUE";
            } else {
                value = "FALSE";
            }
        } else {
            if (!SQL.tableExists("player_option_autobc")) {
                SQL.createTable("player_option_autobc", "player TEXT, player_UUID TEXT, Activate TEXT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_autobc")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_autobc.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_autobc.Activate", true);
                }

                value = String.valueOf(SQL.getInfoString("player_option_autobc", "Activate", "" + p.getUniqueId() + ""));
                SQL.set("player_option_autobc", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_autobc.Activate")) {
                    ConfigPlayerGet.writeBoolean(uuid, "player_option_autobc.Activate", true);
                }

                if (ConfigPlayerGet.getFile(uuid).getBoolean("player_option_autobc.Activate")) {
                    value = "TRUE";
                } else {
                    value = "FALSE";
                }

                SQL.insertData("player, player_UUID, Activate",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_option_autobc");
            }
        }

        return value;
    }
    
    /*
     * Number of connection
     */
    // > Save YAML/SQL
    public static void SaveSQLNumberofConnections(Player p, Integer inte) {
        String uuid = p.getUniqueId().toString();

        ConfigPlayerGet.writeInt(uuid, "player_option_number_connections.number", inte);

        if (!Main.getInstance().getSql().useyamllistplayer) {
            if (!SQL.tableExists("player_option_number_connections")) {
                SQL.createTable("player_option_number_connections", "player TEXT, player_UUID TEXT, number INT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_number_connections")) {
                SQL.set("player_option_number_connections", "number", "" + inte + "", "player_UUID", "" + p.getUniqueId() + "");
                SQL.set("player_option_number_connections", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                SQL.insertData("player, player_UUID, number",
                    " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(inte) + "' ", "player_option_number_connections");
            }
        }
    }

    // > Get the actual value
    public static Integer getNumberOfConnection(Player p) {
        Integer value;
        String uuid = p.getUniqueId().toString();

        if (Main.getInstance().getSql().useyamllistplayer) {
            if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_number_connections.number")) {
                ConfigPlayerGet.writeInt(uuid, "player_option_number_connections.number", 0);
            }

            value = ConfigPlayerGet.getFile(uuid).getInt("player_option_number_connections.number");
        } else {
            if (!SQL.tableExists("player_option_number_connections")) {
                SQL.createTable("player_option_number_connections", "player TEXT, player_UUID TEXT, number INT");
            }

            if (SQL.exists("player_UUID", "" + p.getUniqueId() + "", "player_option_number_connections")) {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_number_connections.number")) {
                    ConfigPlayerGet.writeInt(uuid, "player_option_number_connections.number", 0);
                }
                
                value = SQL.getInfoInt("player_option_number_connections", "number", "" + p.getUniqueId() + "");
                SQL.set("player_option_number_connections", "player", "" + p.getName() + "", "player_UUID", "" + p.getUniqueId() + "");
            } else {
                if (!ConfigPlayerGet.getFile(uuid).isSet("player_option_number_connections.number")) {
                    ConfigPlayerGet.writeInt(uuid, "player_option_number_connections.number", 0);
                }

                value = ConfigPlayerGet.getFile(uuid).getInt("player_option_number_connections.number");
                
                SQL.insertData("player, player_UUID, number",
                        " '" + SQL.q(p.getName()) + "', '" + SQL.q(p.getUniqueId()) + "', '" + SQL.q(value) + "' ", "player_option_number_connections");
            }
        }

        return value;
    }
}