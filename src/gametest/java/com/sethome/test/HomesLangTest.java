package com.sethome.test;

import com.sethome.HomesLang;
import com.sethome.SetHomeMod;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

/**
 * Confirms bundled language files stay in sync and that a translated
 * message key resolves for a player whose client locale is Simplified Chinese.
 */
public class HomesLangTest {
	@GameTest
	public void translatedMessageKeyResolves(GameTestHelper helper) {
		HomesLang.load();
		Set<String> english = HomesLang.keys(HomesLang.DEFAULT_LANGUAGE);
		Set<String> chinese = HomesLang.keys(HomesLang.CHINESE_LANGUAGE);
		helper.assertTrue(!english.isEmpty(), "en_us should contain Homes+ keys");
		helper.assertTrue(english.equals(chinese), "zh_cn and en_us key sets must match. en_us=" + english + " zh_cn=" + chinese);

		String key = "sethome.command.delhome.success";
		helper.assertTrue(HomesLang.has(HomesLang.DEFAULT_LANGUAGE, key), "en_us should contain " + key);
		helper.assertTrue(HomesLang.has(HomesLang.CHINESE_LANGUAGE, key), "zh_cn should contain " + key);

		String englishText = HomesLang.translate(HomesLang.DEFAULT_LANGUAGE, key);
		String chineseText = HomesLang.translate(HomesLang.CHINESE_LANGUAGE, key);
		helper.assertTrue(englishText.contains("Deleted"), "English key should resolve, got " + englishText);
		helper.assertTrue(chineseText.contains("删除"), "Chinese key should resolve, got " + chineseText);
		helper.assertTrue(!chineseText.equals(englishText), "Chinese translation should differ from English");
		helper.assertTrue(!chineseText.equals(key), "Chinese lookup must not fall back to the raw key");

		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.updateOptions(withLanguage(player.clientInformation(), HomesLang.CHINESE_LANGUAGE));
		helper.assertTrue(HomesLang.CHINESE_LANGUAGE.equals(HomesLang.languageOf(player)),
			"player locale should be zh_cn, got " + HomesLang.languageOf(player));

		ChatCapture.start(player);
		helper.assertTrue(runAs(player, "home") == 0, "home without a saved location should fail");
		helper.assertTrue(ChatCapture.anyMatch(player, "还没有设置家"),
			"zh_cn client should see the Chinese missing-home message, got " + ChatCapture.dump(player));
		ChatCapture.stop(player);

		helper.assertTrue(SetHomeMod.currentModVersion() != null, "mod version should still be readable");
		helper.succeed();
	}

	private static ClientInformation withLanguage(ClientInformation current, String language) {
		ChatVisiblity visibility = current.chatVisibility();
		HumanoidArm arm = current.mainHand();
		ParticleStatus particles = current.particleStatus();
		return new ClientInformation(
			language,
			current.viewDistance(),
			visibility,
			current.chatColors(),
			current.modelCustomisation(),
			arm,
			current.textFilteringEnabled(),
			current.allowsListing(),
			particles
		);
	}

	private static int runAs(ServerPlayer player, String command) {
		try {
			return player.level().getServer().getCommands().getDispatcher()
				.execute(command, player.createCommandSourceStack());
		} catch (Exception e) {
			throw new RuntimeException("Failed to run /" + command + ": " + e.getMessage(), e);
		}
	}
}
