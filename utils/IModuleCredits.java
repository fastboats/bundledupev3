package autismdevelopment.exploitaddon.utils;

// Interface mixed into all Meteor modules to support per-module author credits
public interface IModuleCredits {
    String getCredits();
    void setCredits(String credits);
}
