package com.jobs.androidjava.demos;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class DemoRegistry {
    @FunctionalInterface
    private interface Renderer {
        void render(DemoPanel panel, String id);
    }

    private static final Map<String, Renderer> ROUTES = new LinkedHashMap<>();

    static {
        add(TimerLabs.IDS, TimerLabs::render);
        add(MediaGridLab.IDS, MediaGridLab::render);
        add(new String[]{JobsRemoteKitsLab.ID}, (panel, id) -> JobsRemoteKitsLab.render(panel));
        add(new String[]{MobileDatabaseLab.ID}, (panel, id) -> MobileDatabaseLab.render(panel));
        add(DatabaseLabs.IDS, DatabaseLabs::render);
        add(ControlLabs.IDS, ControlLabs::render);
        add(NetworkLabs.IDS, NetworkLabs::render);
        add(ToolLabs.IDS, ToolLabs::render);
        add(ContainerLabs.IDS, ContainerLabs::render);
        add(EngineBridgeLab.IDS, EngineBridgeLab::render);
        add(ParityLabs.IDS, ParityLabs::render);
        add(BusinessLabs.IDS, BusinessLabs::render);
        add(ExtraLabs.IDS, ExtraLabs::render);
        add(HomeLinkageLab.IDS, HomeLinkageLab::render);
        add(new String[]{ContactIndexLab.ID}, (panel, id) -> ContactIndexLab.render(panel));
    }

    private DemoRegistry() { }

    private static void add(String[] ids, Renderer renderer) {
        for (String id : ids) {
            if (ROUTES.put(id, renderer) != null) throw new IllegalStateException("Duplicate Demo route: " + id);
        }
    }

    public static Set<String> routes() {
        return Collections.unmodifiableSet(ROUTES.keySet());
    }

    public static boolean isStandalone(String id) {
        return java.util.Arrays.asList(EngineBridgeLab.IDS).contains(id) || JobsRemoteKitsLab.ID.equals(id) ||
                ContactIndexLab.ID.equals(id) || HomeLinkageLab.supports(id);
    }

    public static boolean render(DemoPanel panel, String id) {
        Renderer renderer = ROUTES.get(id);
        if (renderer == null) return false;
        renderer.render(panel, id);
        return true;
    }
}
