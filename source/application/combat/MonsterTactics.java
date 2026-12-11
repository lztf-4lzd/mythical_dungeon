package source.application.combat;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import source.domain.entity.character.Character;
import source.domain.entity.monster.Monster;
import source.domain.entity.skill.Skill;

@FunctionalInterface
interface MonsterTactics {

    Skill selectTacticalSkill(Character monster, Character target, List<Skill> usableSkills);

    class DefaultTactics implements MonsterTactics {
        @Override
        public Skill selectTacticalSkill(Character monster, Character target, List<Skill> usableSkills) {
            return null;
        }
    }

    class Registry {
        private static final Map<Class<? extends Character>, MonsterTactics> TACTICS_MAP;

        static {
            Map<Class<? extends Character>, MonsterTactics> map = new HashMap<>();
            map.put(Monster.class, new RoleTactics());
            TACTICS_MAP = Collections.unmodifiableMap(map);
        }

        private static final MonsterTactics DEFAULT = new DefaultTactics();

        static MonsterTactics get(Character monster) {
            if (monster == null) return DEFAULT;
            for (Map.Entry<Class<? extends Character>, MonsterTactics> entry : TACTICS_MAP.entrySet()) {
                if (entry.getKey().isInstance(monster)) return entry.getValue();
            }
            return DEFAULT;
        }
    }
}
