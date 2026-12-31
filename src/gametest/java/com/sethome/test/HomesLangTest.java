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
 * Confirms bundled language files stay in sync and that translated
 * message keys resolve for players whose client locale is Simplified
 * Chinese, German, or French.
 */
public class HomesLangTest {
	@GameTest
	public void translatedMessageKeyResolves(GameTestHelper helper) {
		HomesLang.load();
		Set<String> english = HomesLang.keys(HomesLang.DEFAULT_LANGUAGE);
		helper.assertTrue(!english.isEmpty(), "en_us should contain Homes+ keys");
		assertKeysMatch(helper, english, HomesLang.CHINESE_LANGUAGE);
		assertKeysMatch(helper, english, HomesLang.GERMAN_LANGUAGE);
		assertKeysMatch(helper, english, HomesLang.FRENCH_LANGUAGE);

		String key = "sethome.command.delhome.success";
		helper.assertTrue(HomesLang.has(HomesLang.DEFAULT_LANGUAGE, key), "en_us should contain " + key);
		helper.assertTrue(HomesLang.has(HomesLang.CHINESE_LANGUAGE, key), "zh_cn should contain " + key);
		helper.assertTrue(HomesLang.has(HomesLang.GERMAN_LANGUAGE, key), "de_de should contain " + key);
		helper.assertTrue(HomesLang.has(HomesLang.FRENCH_LANGUAGE, key), "fr_fr should contain " + key);

		String englishText = HomesLang.translate(HomesLang.DEFAULT_LANGUAGE, key);
		String chineseText = HomesLang.translate(HomesLang.CHINESE_LANGUAGE, key);
		String germanText = HomesLang.translate(HomesLang.GERMAN_LANGUAGE, key);
		String frenchText = HomesLang.translate(HomesLang.FRENCH_LANGUAGE, key);
		helper.assertTrue(englishText.contains("Deleted"), "English key should resolve, got " + englishText);
		helper.assertTrue(chineseText.contains("删除"), "Chinese key should resolve, got " + chineseText);
		helper.assertTrue(germanText.contains("gelöscht"), "German key should resolve, got " + germanText);
		helper.assertTrue(frenchText.contains("supprimé"), "French key should resolve, got " + frenchText);
		helper.assertTrue(!chineseText.equals(englishText), "Chinese translation should differ from English");
		helper.assertTrue(!germanText.equals(englishText), "German translation should differ from English");
		helper.assertTrue(!frenchText.equals(englishText), "French translation should differ from English");
		helper.assertTrue(!chineseText.equals(key), "Chinese lookup must not fall back to the raw key");
		helper.assertTrue(!germanText.equals(key), "German lookup must not fall back to the raw key");
		helper.assertTrue(!frenchText.equals(key), "French lookup must not fall back to the raw key");

		assertLocaleMessage(helper, HomesLang.CHINESE_LANGUAGE, "还没有设置家", "zh_cn");
		assertLocaleMessage(helper, HomesLang.GERMAN_LANGUAGE, "noch kein Home gesetzt", "de_de");
		assertLocaleMessage(helper, HomesLang.FRENCH_LANGUAGE, "pas encore défini de home", "fr_fr");

		helper.assertTrue(SetHomeMod.currentModVersion() != null, "mod version should still be readable");
		helper.succeed();
	}

	private static void assertKeysMatch(GameTestHelper helper, Set<String> english, String language) {
		Set<String> translated = HomesLang.keys(language);
		helper.assertTrue(english.equals(translated),
			language + " and en_us key sets must match. en_us=" + english + " " + language + "=" + translated);
	}

	private static void assertLocaleMessage(GameTestHelper helper, String language, String needle, String label) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.updateOptions(withLanguage(player.clientInformation(), language));
		helper.assertTrue(language.equals(HomesLang.languageOf(player)),
			"player locale should be " + label + ", got " + HomesLang.languageOf(player));

		ChatCapture.start(player);
		helper.assertTrue(runAs(player, "home") == 0, "home without a saved location should fail");
		helper.assertTrue(ChatCapture.anyMatch(player, needle),
			label + " client should see the translated missing-home message, got " + ChatCapture.dump(player));
		ChatCapture.stop(player);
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
