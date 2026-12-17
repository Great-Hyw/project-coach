package cn.projectcoach;

/** Stable, per-exercise Java names prevent collisions in a shared IDEA project. */
public final class ExerciseNames {
    private ExerciseNames() {}
    public static String javaClass(String id) {
        StringBuilder name = new StringBuilder();
        for (String part : id.split("-")) name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        return name.append("Exercise").toString();
    }
    public static String rename(String text, String id) {
        return text.replaceAll("\\bPractice\\b", javaClass(id));
    }
    public static ExerciseMaterial material(String id, ExerciseMaterial value) {
        if (!value.fileName().equals("Practice.java")) return value;
        return new ExerciseMaterial(javaClass(id) + ".java", rename(value.solution(), id), rename(value.explanation(), id));
    }
}
