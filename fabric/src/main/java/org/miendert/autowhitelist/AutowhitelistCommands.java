package org.miendert.autowhitelist;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.loader.impl.util.Arguments;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import org.miendert.localize.Localize;

public class AutowhitelistCommands {

    public static int fetchWhitelist(CommandContext<CommandSourceStack> context, Autowhitelist autowhitelist){
        autowhitelist.fetchWhitelist(true);
        PlayerChatMessage playerChatMessage = PlayerChatMessage.system(autowhitelist.getLocalize().getText("ffetch"));
            context.getSource().sendSuccess(() -> Component.literal(autowhitelist.getLocalize().getText("ffetch")),false);

        return 1;
    }

    public static int changeLanguage(CommandContext<CommandSourceStack> context, Autowhitelist autowhitelist, Arguments arguments){
        String value = StringArgumentType.getString(context, "value");
        Localize localize = autowhitelist.getLocalize();

        if(localize.getAvailableLocales().contains(value) || localize.getSelectedLocale().equals(value)){
            context.getSource().sendFailure(Component.literal(localize.getText("lerror")));
            return 0;
        }

        localize.setSelectedLocale(value);
        localize.reload();
        return 1;
    }

    public static int dummyCommand(CommandContext<CommandSourceStack> context, Autowhitelist autowhitelist){
        context.getSource().sendSuccess(() -> Component.literal(autowhitelist.getLocalize().getText("usage")), false);
        return 1;
    }

}
