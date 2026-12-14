package com.jobs.androidjava.shell;

public class ShellColors {
    public final boolean dark;
    public final int bg, surface, raised, border, text, muted, accent, onAccent, danger;
    public final int pressed, plainBackground, groupBackground, matchBackground, matchText, homeAccent, homeSelection, homeCard, homeSupporting, containerSecondary;

    ShellColors(boolean dark) {
        this.dark = dark;
        bg = dark ? 0xff15161a : 0xfff2f2f7;
        surface = dark ? 0xff222328 : 0xffffffff;
        raised = dark ? 0xff303138 : 0xffe8eaf4;
        border = dark ? 0xff41434d : 0xffd5d7e0;
        text = dark ? 0xfff7f7fb : 0xff191a20;
        muted = dark ? 0xffaeb0be : 0xff555866;
        accent = dark ? 0xff8cbdff : 0xff005fc7;
        onAccent = dark ? 0xff101928 : 0xffffffff;
        danger = dark ? 0xffff9ca6 : 0xffae2032;
        pressed = dark ? 0x448cbdff : 0x22005fc7;
        plainBackground = dark ? 0xff101012 : surface;
        groupBackground = dark ? 0xff222225 : 0xfff0f0f6;
        matchBackground = dark ? 0xff55555c : 0xffffde69;
        matchText = dark ? 0xffffffff : 0xff211900;
        homeAccent = dark ? 0xffffc58e : 0xff853c00;
        homeSelection = dark ? 0xff482d1b : 0xfffff1df;
        homeCard = dark ? 0xff302639 : 0xfff4ecfa;
        homeSupporting = dark ? 0xffd0c4d8 : 0xff594b65;
        containerSecondary = dark ? 0xff1c1c1e : 0xfff2f2f7;
    }
}
