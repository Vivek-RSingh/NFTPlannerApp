public final class Debug {
    private Debug() {}

    public static boolean isEnabled() {
        try {
            String prop = System.getProperty("planner.debug");
            if (prop != null) return prop.equalsIgnoreCase("true");
            String env = System.getenv("PLANNER_DEBUG");
            return env != null && env.equalsIgnoreCase("true");
        } catch (SecurityException ignored) {
            return false;
        }
    }
}
