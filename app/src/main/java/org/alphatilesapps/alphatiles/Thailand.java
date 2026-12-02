package org.alphatilesapps.alphatiles;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Random;

import com.segment.analytics.Analytics;
import com.segment.analytics.Properties;

import static android.graphics.Color.WHITE;
import static org.alphatilesapps.alphatiles.Start.*;

public class Thailand extends GameActivity {
    ArrayList<Start.Word> fourWordChoices = new ArrayList<>();
    ArrayList<Start.Tile> fourTileChoices = new ArrayList<>();
    ArrayList<Start.Syllable> fourSyllableChoices = new ArrayList<>();

    private static final String[] TYPES = {"TILE_LOWER", "TILE_UPPER", "TILE_AUDIO", "WORD_TEXT",
            "WORD_IMAGE", "WORD_AUDIO", "SYLLABLE_TEXT", "SYLLABLE_AUDIO","CONTEXTUAL","TILE_VIDEO","WORD_VIDEO"};

    String refType;
    Start.Tile refTile;
    Start.Syllable refSyllable;
    String refString;
    String refTileType;
    String refStringLast = "";
    String refStringSecondToLast = "";
    String refStringThirdToLast = "";
    String choiceType;
    String chosenItemText;
    int refColor;
    int challengeLevelThai;
    int correctButtonIndex;
    VideoView refVideo;
    VideoView[] choiceVideos = new VideoView[4];
    private static final int[] CHOICE_VIDEO_IDS = {
            R.id.choiceVideo01, R.id.choiceVideo02, R.id.choiceVideo03, R.id.choiceVideo04
    };
    boolean requireVideoRef;
    boolean requireVideoChoices;

    protected static final int[] GAME_BUTTONS = {
            R.id.choice01, R.id.choice02, R.id.choice03, R.id.choice04
    };
    @Override
    protected int[] getGameButtons() {
        return GAME_BUTTONS;
    }

    protected int[] getWordImages() {
        return null;
    }

    private static final int[][] GUIDELINE_MAPPINGS_THAI = {
            // Common Horizontal Guidelines
            {R.id.horGuidelineStatusTop, R.dimen.horGuidelineStatusTop},
            {R.id.horGuidelineStatusMiddle, R.dimen.horGuidelineStatusMiddle},
            {R.id.horGuidelineStatusBottom, R.dimen.horGuidelineStatusBottom},
            {R.id.horGuidelineOptionsTop, R.dimen.horGuidelineOptionsTop},
            {R.id.horGuidelineOptionsBottom, R.dimen.horGuidelineOptionsBottom},

            // Specific Horizontal Guidelines
            {R.id.horGuidelineRefTop, R.dimen.thailand_horGuidelineRefTop},
            {R.id.horGuidelineRefBottom, R.dimen.thailand_horGuidelineRefBottom},
            {R.id.horGuidelineRow1TilesTop, R.dimen.thailand_horGuidelineRow1TilesTop},
            {R.id.horGuidelineRow1TilesBottom, R.dimen.thailand_horGuidelineRow1TilesBottom},
            {R.id.horGuidelineRow2TilesTop, R.dimen.thailand_horGuidelineRow2TilesTop},
            {R.id.horGuidelineRow2TilesBottom, R.dimen.thailand_horGuidelineRow2TilesBottom},

            // Common Vertical Guidelines
            {R.id.verGuidelineGameNoLeft, R.dimen.verGuidelineGameNoLeft},
            {R.id.verGuidelineGameNoCLBorder, R.dimen.verGuidelineGameNoCLBorder},
            {R.id.verGuidelineCLStageBorder, R.dimen.verGuidelineCLStageBorder},
            {R.id.verGuidelineStageBarsBorder, R.dimen.verGuidelineStageBarsBorder},
            {R.id.verGuidelineBarsPointsBorder, R.dimen.verGuidelineBarsPointsBorder},
            {R.id.verGuidelinePointsRight, R.dimen.verGuidelinePointsRight},
            {R.id.verGuidelineOptionsLeft, R.dimen.verGuidelineOptionsLeft},
            {R.id.verGuidelineOptionsRight, R.dimen.verGuidelineOptionsRight},

            // Specific Vertical Guidelines
            {R.id.verGuidelineRefLeft, R.dimen.thailand_verGuidelineRefLeft},
            {R.id.verGuidelineRefRight, R.dimen.thailand_verGuidelineRefRight},
            {R.id.verGuidelineTilesLeft, R.dimen.thailand_verGuidelineTilesLeft},
            {R.id.verGuidelineCol1TilesRight, R.dimen.thailand_verGuidelineCol1TilesRight},
            {R.id.verGuidelineCol2TilesLeft, R.dimen.thailand_verGuidelineCol2TilesLeft},
            {R.id.verGuidelineTilesRight, R.dimen.thailand_verGuidelineTilesRight},
    };

    private static final int[][] GUIDELINE_MAPPINGS_THAI2 = {
            // Common Horizontal Guidelines
            {R.id.horGuidelineStatusTop, R.dimen.horGuidelineStatusTop},
            {R.id.horGuidelineStatusMiddle, R.dimen.horGuidelineStatusMiddle},
            {R.id.horGuidelineStatusBottom, R.dimen.horGuidelineStatusBottom},
            {R.id.horGuidelineOptionsTop, R.dimen.horGuidelineOptionsTop},
            {R.id.horGuidelineOptionsBottom, R.dimen.horGuidelineOptionsBottom},

            // Specific Horizontal Guidelines
            {R.id.horGuidelineRefTop, R.dimen.thailand2_horGuidelineRefTop},
            {R.id.horGuidelineRefBottom, R.dimen.thailand2_horGuidelineRefBottom},
            {R.id.horGuidelineRow1TilesTop, R.dimen.thailand2_horGuidelineRow1TilesTop},
            {R.id.horGuidelineRow1TilesBottom, R.dimen.thailand2_horGuidelineRow1TilesBottom},
            {R.id.horGuidelineRow2TilesTop, R.dimen.thailand2_horGuidelineRow2TilesTop},
            {R.id.horGuidelineRow2TilesBottom, R.dimen.thailand2_horGuidelineRow2TilesBottom},
            {R.id.horGuidelineRow3TilesTop, R.dimen.thailand2_horGuidelineRow3TilesTop},
            {R.id.horGuidelineRow3TilesBottom, R.dimen.thailand2_horGuidelineRow3TilesBottom},
            {R.id.horGuidelineRow4TilesTop, R.dimen.thailand2_horGuidelineRow4TilesTop},
            {R.id.horGuidelineRow4TilesBottom, R.dimen.thailand2_horGuidelineRow4TilesBottom},

            // Common Vertical Guidelines
            {R.id.verGuidelineGameNoLeft, R.dimen.verGuidelineGameNoLeft},
            {R.id.verGuidelineGameNoCLBorder, R.dimen.verGuidelineGameNoCLBorder},
            {R.id.verGuidelineCLStageBorder, R.dimen.verGuidelineCLStageBorder},
            {R.id.verGuidelineStageBarsBorder, R.dimen.verGuidelineStageBarsBorder},
            {R.id.verGuidelineBarsPointsBorder, R.dimen.verGuidelineBarsPointsBorder},
            {R.id.verGuidelinePointsRight, R.dimen.verGuidelinePointsRight},
            {R.id.verGuidelineOptionsLeft, R.dimen.verGuidelineOptionsLeft},
            {R.id.verGuidelineOptionsRight, R.dimen.verGuidelineOptionsRight},

            // Specific Vertical Guidelines
            {R.id.verGuidelineRefLeft, R.dimen.thailand2_verGuidelineRefLeft},
            {R.id.verGuidelineRefRight, R.dimen.thailand2_verGuidelineRefRight},
            {R.id.verGuidelineTilesLeft, R.dimen.thailand2_verGuidelineTilesLeft},
            {R.id.verGuidelineTilesRight, R.dimen.thailand2_verGuidelineTilesRight},
    };

    @Override
    protected int getAudioInstructionsResID() {
        Resources res = context.getResources();
        int audioInstructionsResID;
        try {
            audioInstructionsResID = res.getIdentifier(Start.gameList.get(gameNumber - 1)
                    .instructionAudioName, "raw", context.getPackageName());
        } catch (NullPointerException e) {
            audioInstructionsResID = -1;
        }
        return audioInstructionsResID;
    }

    @Override
    protected void hideInstructionAudioImage() {

        ImageView instructionsButton = (ImageView) findViewById(R.id.instructions);
        instructionsButton.setVisibility(View.GONE);
        
    }


    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateGuidelines();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = this;

        // If challengeLevel is 235, then:
        // challengeLevelThai = 2 (distractors not random)
        // refType = "TILE_AUDIO" (1-indexed index in the TYPES array)
        // choiceType = "WORD_IMAGE" (1-indexed index in the TYPES array)
        String clString = String.valueOf(challengeLevel);
        challengeLevelThai = Integer.parseInt(clString.substring(0, 1));
        // Adding video options makes TYPES.length() > 9, so a new type of parsing was needed
        //     to support values of 10 or higher.
        // Preserving the original behavior for clStrings with 3 values...
        if (clString.length() == 3) {
            refType = TYPES[Integer.parseInt(clString.substring(1, 2)) - 1];
            choiceType = TYPES[Integer.parseInt(clString.substring(2, 3)) - 1];
        // ...and using the new 0-padded parsing otherwise. E.g: 20305 would be identical to the example above
        } else if (clString.length() == 5){
            refType = TYPES[Integer.parseInt(clString.substring(1, 3)) - 1];
            choiceType = TYPES[Integer.parseInt(clString.substring(3, 5)) - 1];
        } else {
            throw new IllegalArgumentException("Unexpected challenge level format: " + clString);
        }

        // Explicitly call out invalid choice/reference pairings instead of them failing quietly
        String unsupportedReason = unsupportedCombinationReason(refType, choiceType);
        if (unsupportedReason != null) {
            throw new IllegalArgumentException("Unsupported Thailand challenge level " + challengeLevel
                    + " (" + refType + " reference, " + choiceType + " choices): " + unsupportedReason);
        }

        int gameID = 0;
        if (choiceType.equals("WORD_TEXT")) {
            setContentView(R.layout.thailand2);
            gameID = R.id.thailand2CL;
        } else {
            setContentView(R.layout.thailand);
            gameID = R.id.thailandCL;
        }

        updateGuidelines();

        requireVideoRef = refType.equals("WORD_VIDEO") || choiceType.equals("WORD_VIDEO");
        requireVideoChoices = choiceType.equals("WORD_VIDEO");
        refVideo = findViewById(R.id.referenceVideo);
        if (requireVideoChoices) {
            for (int i = 0; i < 4; i++) {
                choiceVideos[i] = findViewById(CHOICE_VIDEO_IDS[i]);
                final int index = i;
                TextView choiceButton = findViewById(GAME_BUTTONS[i]);
                choiceButton.setOnLongClickListener(v -> {
                    playChoicePreview(index);
                    return true; // consume it so releasing the press doesn't count as a tap
                });
            }
        }

        ActivityLayouts.applyEdgeToEdge(this, gameID);
        ActivityLayouts.setStatusAndNavColors(this);

        if (scriptDirection.equals("RTL")) {
            ImageView instructionsImage = (ImageView) findViewById(R.id.instructions);
            ImageView repeatImage = (ImageView) findViewById(R.id.repeatImage);
            instructionsImage.setRotationY(180);
            repeatImage.setRotationY(180);
            fixConstraintsRTL(gameID);
        }

        if (getAudioInstructionsResID() == 0) {
            hideInstructionAudioImage();
        }

        visibleGameButtons = GAME_BUTTONS.length;
        updateView();
        incorrectAnswersSelected = new ArrayList<>(3);
        for (int i = 0; i < 3; i++) {
            incorrectAnswersSelected.add("");
        }
        playAgain();
        setUpInitialView();
        updateView();

    }

    private void updateGuidelines() {
        View rootView = findViewById(android.R.id.content);
        if (choiceType.equals("WORD_TEXT")) {
            GuidelineUtils.applyGuidelines(rootView, this, GUIDELINE_MAPPINGS_THAI2);
        } else {
            GuidelineUtils.applyGuidelines(rootView, this, GUIDELINE_MAPPINGS_THAI);
        }
    }

    // Returns why a reference/choice type pairing isn't supported, or null if it is supported
    private static String unsupportedCombinationReason(String refType, String choiceType) {
        if (choiceType.contains("AUDIO")) {
            return "choices cannot be audio";
        }
        if (refType.contains("SYLLABLE") && choiceType.contains("TILE")) {
            return "tile choices are not supported with a syllable reference";
        }
        if (refType.contains("WORD") && choiceType.contains("SYLLABLE")) {
            return "syllable choices are not supported with a word reference";
        }
        return null;
    }

    public void repeatGame(View view) {
        if (!repeatLocked) {
            playAgain();
        }

    }

    public void playAgain() {

        repeatLocked = true;
        setAdvanceArrowToGray();

        TextView refItem = findViewById(R.id.referenceItem);
        refItem.setText("");
        refItem.setBackgroundResource(0);

        Random rand = new Random();
        int randomNum = rand.nextInt(4); // 5 colors
        String refColorStr = colorList.get(randomNum);
        refColor = Color.parseColor(refColorStr);

        // If either or both elements are word-based, then three IF statements, but if both elements are tile-based, then WHILE LOOP

        // BLOCK_01
        if (refType.contains("WORD") || (choiceType.contains("WORD") && !refType.contains("SYLLABLE"))) {
            if (refType.equals("TILE_LOWER") || refType.equals("TILE_AUDIO") || choiceType.equals("TILE_LOWER")) {
                boolean freshTile = false;
                int freshChecks = 0;
                while (!freshTile) {
                    chooseRefWord();
                    freshChecks++;
                    parsedRefWordTileArray = tileList.parseWordIntoTiles(refWord.wordInLOP, refWord);
                    refTile = firstAudibleTile(refWord);
                    refString = refTile.text;
                    refTileType = refTile.typeOfThisTileInstance;
                    while (challengeLevelThai == 1 && refTileType.equals("T")) {
                        // JP: disallow tone marker from being reference in level 1
                        chooseRefWord();
                        parsedRefWordTileArray = tileList.parseWordIntoTiles(refWord.wordInLOP, refWord);
                        refTile = firstAudibleTile(refWord);
                        refString = refTile.text;
                        refTileType = refTile.typeOfThisTileInstance;
                    }
                    freshTile = verifyFreshTile(refString, freshChecks);
                }

            // BLOCK_02
            } else if (refType.equals("TILE_UPPER") || choiceType.equals("TILE_UPPER")) {
                boolean freshTile = false;
                int freshChecks = 0;
                while (!freshTile) {
                    chooseRefWord();
                    freshChecks++;
                    parsedRefWordTileArray = tileList.parseWordIntoTiles(refWord.wordInLOP, refWord);
                    refTile = firstAudibleTile(refWord);
                    refString = refTile.upper;
                    refTileType = refTile.typeOfThisTileInstance;
                    while (challengeLevelThai == 1 && refTileType.equals("T")) {
                        // JP: disallow tone marker from being reference in level 1
                        chooseRefWord();
                        parsedRefWordTileArray = tileList.parseWordIntoTiles(refWord.wordInLOP, refWord);
                        refTile = firstAudibleTile(refWord);
                        refString = refTile.upper;
                        refTileType =  refTile.typeOfThisTileInstance;
                    }
                    // SAD should never be first tile linguistically, so no need to programatically filter out
                    freshTile = verifyFreshTile(refString, freshChecks);
                }

            // BLOCK_03
            } else if (refType.contains("WORD") && choiceType.contains("WORD")) {
                boolean freshTile = false;
                int freshChecks = 0;
                while (!freshTile) {
                    chooseRefWord();
                    freshChecks++;
                    parsedRefWordTileArray = tileList.parseWordIntoTiles(refWord.wordInLOP, refWord);
                    refTile = firstAudibleTile(refWord);
                    refString = refTile.text;
                    refTileType = refTile.typeOfThisTileInstance;
                    while (challengeLevelThai == 1 && refTileType.equals("T")) {
                        // JP: disallow tone marker from being reference in level 1
                        chooseRefWord();
                        freshChecks++;
                        parsedRefWordTileArray = tileList.parseWordIntoTiles(refWord.wordInLOP, refWord);
                        refTile = firstAudibleTile(refWord);
                        refString = refTile.text;
                        refTileType = refTile.typeOfThisTileInstance;
                    }
                    freshTile = verifyFreshTile(refString, freshChecks);
                }

            }

        // BLOCK_04
        } else if (choiceType.contains("SYLLABLE") && refType.contains("SYLLABLE")) {
            boolean freshSyllable = false;
            while (!freshSyllable) {
                int randomNum2 = rand.nextInt(syllableList.size());
                refSyllable = syllableList.get(randomNum2);
                refString = syllableList.get(randomNum2).text;
                if (!refString.equals(refStringLast)
                        && !refString.equals(refStringSecondToLast)
                        && !refString.equals(refStringThirdToLast)) {
                    freshSyllable = true;
                    refStringThirdToLast = refStringSecondToLast;
                    refStringSecondToLast = refStringLast;
                    refStringLast = refString;
                }
            }

        // BLOCK_05
        } else if (choiceType.contains("WORD") && refType.contains("SYLLABLE")) {
            boolean freshSyllable = false;
            while (!freshSyllable) {
                chooseWord();
                parsedRefWordSyllableArray = syllableList.parseWordIntoSyllables(refWord);
                refSyllable = parsedRefWordSyllableArray.get(0);
                refString = parsedRefWordSyllableArray.get(0).text;
                if (!refString.equals(refStringLast)
                        && !refString.equals(refStringSecondToLast)
                        && !refString.equals(refStringThirdToLast)) {
                    freshSyllable = true;
                    refStringThirdToLast = refStringSecondToLast;
                    refStringSecondToLast = refStringLast;
                    refStringLast = refString;
                }
            }

        // BLOCK_06
        } else {
            // Makes sure that the reference tile chosen is not a glottal stop for ex;
            // Ensure that chosen tile is a consonant or vowel
            if (refType.equals("TILE_LOWER") || refType.equals("TILE_AUDIO")) {
                boolean freshTile = false;
                int freshChecks = 0;
                while (!freshTile || !(CorV.contains(refTile))) {
                    int randomTileIndex = rand.nextInt(cumulativeStageBasedTileList.size());
                    freshChecks++;
                    refTile = cumulativeStageBasedTileList.get(randomTileIndex);
                    refString = refTile.text;
                    refTileType = refTile.typeOfThisTileInstance;
                    while (challengeLevelThai == 1 && refTileType.matches("(T|AD|D|PC)")) {
                        // JP: Disallow tone marks, diacritics, and silent consonants from being reference in level 1
                        freshChecks++;
                        randomTileIndex = rand.nextInt(cumulativeStageBasedTileList.size());
                        refTile = cumulativeStageBasedTileList.get(randomTileIndex);
                        refString = refTile.text;
                        refTileType = refTile.typeOfThisTileInstance;
                    }
                    freshTile = verifyFreshTile(refString, freshChecks);
                }
            }
            // BLOCK_07
            if (refType.equals("TILE_UPPER")) {
                boolean freshTile = false;
                int freshChecks = 0;

                while (!freshTile || refTileType.equals("X")) {
                    int randomTileIndex = rand.nextInt(cumulativeStageBasedTileList.size());
                    freshChecks++;
                    refTile = cumulativeStageBasedTileList.get(randomTileIndex);
                    refString = refTile.upper;
                    refTileType = refTile.typeOfThisTileInstance;
                    while (challengeLevelThai == 1 && refTileType.matches("(T|AD|D|PC)")) {
                        // JP: Disallow tone marks, diacritics, and silent consonants from being reference in level 1
                        randomTileIndex = rand.nextInt(cumulativeStageBasedTileList.size());
                        freshChecks++;
                        refTile = cumulativeStageBasedTileList.get(randomTileIndex);
                        refString = refTile.upper;
                        refTileType = refTile.typeOfThisTileInstance;
                    }
                    freshTile = verifyFreshTile(refString, freshChecks);
                }
            }
        }
        switch (refType) {
            case "SYLLABLE_TEXT":
            case "TILE_LOWER":
            case "TILE_UPPER":
                refItem.setBackgroundColor(refColor);
                refItem.setTextColor(Color.parseColor("#FFFFFF")); // white
                refItem.setText(refString);
                break;
            case "TILE_AUDIO":
                refItem.setBackgroundResource(R.drawable.zz_click_for_tile_audio);
                break;
            case "SYLLABLE_AUDIO":
                refItem.setBackgroundResource(R.drawable.zz_click_for_syllable_audio);
                break;
            case "WORD_TEXT":
                refItem.setBackgroundColor(WHITE);
                refItem.setTextColor(Color.parseColor("#000000")); // black
                refItem.setText(wordList.stripInstructionCharacters(refWord.wordInLOP));
                break;
            case "WORD_IMAGE":
                int resID1 = getResources().getIdentifier(refWord.wordInLWC, "drawable", getPackageName());
                refItem.setBackgroundResource(resID1);
                refItem.setText("");
                break;
            case "WORD_AUDIO":
                refItem.setBackgroundResource(R.drawable.zz_click_for_word_audio);
                break;
            case "WORD_VIDEO":
                prepareVideo(refVideo, refWord, false);
                break;
            default:
                break;
        }

        if (choiceType.equals("TILE_LOWER") || choiceType.equals("TILE_UPPER")) {
            fourTileChoices = tileListNoSAD.returnFourTileChoices(refTile, challengeLevelThai, refTileType, cumulativeStageBasedTileList);
            // challengeLevelThai 1 = pull random tiles for wrong choices
            // challengeLevelThai 2 = pull distractor tiles for wrong choices
        } else if ((choiceType.equals("WORD_TEXT") || choiceType.equals("WORD_IMAGE")) && (!refType.contains("SYLLABLE"))) {
            fourWordChoices = wordList.returnFourWords(refWord, refTile, challengeLevelThai, refType);
            // challengeLevelThai 1 = pull words that begin with random tiles (not distractor, not same) for wrong choices
            // challengeLevelThai 2 = pull words that begin with distractor tiles (or if not random) for wrong choices
            // challengeLevelThai 3 = pull words that begin with same tile (as correct word) for wrong choices
        } else if (refType.contains("SYLLABLE") && (choiceType.contains("WORD"))) {
            fourWordChoices = syllableList.returnFourWordChoices(refString, challengeLevelThai);
        } else if (refType.contains("SYLLABLE") && (choiceType.contains("SYLLABLE"))) {
            fourSyllableChoices = syllableList.returnFourSyllableChoices(refString, challengeLevelThai);
        } else if ((choiceType.equals("WORD_TEXT") || choiceType.equals("WORD_IMAGE") || choiceType.equals("WORD_VIDEO"))
            && (!refType.contains("SYLLABLE"))) {
            fourWordChoices = wordList.returnFourWords(refWord, refTile, challengeLevelThai, refType, requireVideoChoices);
        }

        switch (choiceType) {
            case "TILE_LOWER":
                for (int t = 0; t < GAME_BUTTONS.length; t++) {
                    TextView choiceButton = findViewById(GAME_BUTTONS[t]);
                    String choiceColorStr = "#A9A9A9"; // dark gray
                    int choiceColorNo = Color.parseColor(choiceColorStr);
                    choiceButton.setBackgroundColor(choiceColorNo);
                    choiceButton.setTextColor(Color.parseColor("#000000")); // black
                    choiceButton.setText(fourTileChoices.get(t).text);
                }
                break;
            case "TILE_UPPER":
                for (int t = 0; t < GAME_BUTTONS.length; t++) {
                    TextView choiceButton = findViewById(GAME_BUTTONS[t]);
                    String choiceColorStr = "#A9A9A9"; // dark gray
                    int choiceColorNo = Color.parseColor(choiceColorStr);
                    choiceButton.setBackgroundColor(choiceColorNo);
                    choiceButton.setTextColor(Color.parseColor("#000000")); // black
                    choiceButton.setText(fourTileChoices.get(t).upper);
                }
                break;
            case "WORD_TEXT":
                for (int t = 0; t < GAME_BUTTONS.length; t++) {
                    TextView choiceButton = findViewById(GAME_BUTTONS[t]);
                    String choiceColorStr = "#A9A9A9"; // dark gray - JP edited
                    int choiceColorNo = Color.parseColor(choiceColorStr);
                    choiceButton.setBackgroundColor(choiceColorNo);
                    choiceButton.setTextColor(Color.parseColor("#000000")); // black
                    choiceButton.setText(wordList.stripInstructionCharacters(fourWordChoices.get(t).wordInLOP));
                    if (refType.contains("SYLLABLE") && !hasSyllableAudio) {
                        choiceButton.setClickable(true);
                    }
                }
                break;
            case "WORD_IMAGE":
                for (int t = 0; t < GAME_BUTTONS.length; t++) {
                    TextView choiceButton = findViewById(GAME_BUTTONS[t]);
                    int resID = getResources().getIdentifier(fourWordChoices.get(t).wordInLWC, "drawable", getPackageName());
                    choiceButton.setBackgroundResource(0);
                    choiceButton.setBackgroundResource(resID);
                    choiceButton.setText("");
                    if (refType.contains("SYLLABLE") && !hasSyllableAudio) {
                        choiceButton.setClickable(true);
                    }
                }
                break;
            case "SYLLABLE_TEXT":
                for (int t = 0; t < GAME_BUTTONS.length; t++) {
                    TextView choiceButton = findViewById(GAME_BUTTONS[t]);
                    String choiceColorStr = "#A9A9A9"; // dark gray - JP edited
                    int choiceColorNo = Color.parseColor(choiceColorStr);
                    choiceButton.setBackgroundColor(choiceColorNo);
                    choiceButton.setTextColor(Color.parseColor("#000000")); // black
                    choiceButton.setText(fourSyllableChoices.get(t).text);
                    if (!hasSyllableAudio) {
                        choiceButton.setClickable(true);
                    }
                }
                break;
            case "WORD_VIDEO":
                for (int t = 0; t < GAME_BUTTONS.length; t++) {
                    TextView choiceButton = findViewById(GAME_BUTTONS[t]);
                    choiceButton.setBackgroundResource(0);
                    choiceButton.setText("");
                    prepareVideo(choiceVideos[t], fourWordChoices.get(t), true);
                }
                break;
            default:
                break;
        }
        switch (refType) {
            case "SYLLABLE_AUDIO":
            case "SYLLABLE_TEXT":
                if (hasSyllableAudio) {
                    playActiveSyllableClip(false);
                }
                break;
            case "TILE_LOWER":
            case "TILE_UPPER":
            case "TILE_AUDIO":
                playActiveTileClip(false);
                break;
            case "WORD_TEXT":
            case "WORD_IMAGE":
            case "WORD_AUDIO":
                playActiveWordClip(false);
                break;
            case "WORD_VIDEO":
                playActiveWordVideo(false);
                break;
        }
        for (int i = 0; i < 3; i++) {
            incorrectAnswersSelected.set(i, "");
        }
        incorrectOnLevel = 0;
        determineCorrectButtonIndex();
        levelBegunTime = System.currentTimeMillis();
    }

    private boolean verifyFreshTile(String refString, int freshChecks) {
        if ((!refString.equalsIgnoreCase(refStringLast)
                && !refString.equalsIgnoreCase(refStringSecondToLast)
                && !refString.equalsIgnoreCase(refStringThirdToLast))
                || freshChecks > 25) {
            refStringThirdToLast = refStringSecondToLast;
            refStringSecondToLast = refStringLast;
            refStringLast = refTile.text;
            return true;
        }
        return false;
    }

    private void determineCorrectButtonIndex() {

        for (int b = 0; b < GAME_BUTTONS.length; b++) {

            String refItemText = null;
            TextView refItem = findViewById(R.id.referenceItem);

            switch (refType) {
                case "TILE_LOWER":
                case "TILE_UPPER":
                case "TILE_AUDIO":
                case "SYLLABLE_AUDIO":
                    refItemText = refString;
                    break;
                case "WORD_TEXT":
                case "SYLLABLE_TEXT":
                    refItemText = refItem.getText().toString();
                    break;
                case "WORD_IMAGE":
                case "WORD_AUDIO":
                case "WORD_VIDEO":
                    refItemText = wordList.stripInstructionCharacters(refWord.wordInLOP);
                    break;
                default:
                    break;
            }

            TextView chosenItem = findViewById(GAME_BUTTONS[b]);
            if (refType.contains("SYLLABLE") && choiceType.contains("WORD")) {
                chosenItemText = fourWordChoices.get(b).wordInLOP; // don't strip periods
            } else if (!choiceType.equals("WORD_IMAGE") && !choiceType.equals("WORD_VIDEO")) {
                chosenItemText = chosenItem.getText().toString(); // all cases except WORD_IMAGE and WORD_VIDEO
            } else {
                chosenItemText = wordList.stripInstructionCharacters(fourWordChoices.get(b).wordInLOP); // when WORD_IMAGE or WORD_VIDEO
            }

            switch (choiceType) {
                case "TILE_LOWER":
                    switch (refType) {
                        case "TILE_LOWER":
                        case "TILE_AUDIO":
                        case "TILE_UPPER":
                            if (refItemText != null && chosenItemText.equals(refTile.text)) {
                                correctButtonIndex = b;
                            }
                            break;
                        case "WORD_TEXT":
                        case "WORD_IMAGE":
                        case "WORD_AUDIO":
                        case "WORD_VIDEO":
                            Tile firstAudibleTileInRefWord = firstAudibleTile(refWord);
                            if (firstAudibleTileInRefWord.text.equals(chosenItemText)) {
                                correctButtonIndex = b;
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case "TILE_UPPER":
                    switch (refType) {
                        case "TILE_LOWER":
                        case "TILE_AUDIO":
                        case "TILE_UPPER":
                            if (chosenItemText.equals(refTile.upper)) {
                                correctButtonIndex = b;
                            }
                            break;
                        case "WORD_TEXT":
                        case "WORD_IMAGE":
                        case "WORD_AUDIO":
                        case "WORD_VIDEO":
                            Tile firstAudibleTileInRefWord = firstAudibleTile(refWord);
                            if (chosenItemText.equals(firstAudibleTileInRefWord.upper)) {
                                correctButtonIndex = b;
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case "WORD_TEXT":
                case "WORD_IMAGE":
                case "WORD_VIDEO":
                    ArrayList<Start.Syllable> parsedChosenWordSyllableArray;
                    Tile firstAudibleTileInWordChoice;
                    switch (refType) {
                        case "TILE_LOWER":
                        case "TILE_AUDIO":
                            firstAudibleTileInWordChoice = firstAudibleTile(fourWordChoices.get(b));
                            if (firstAudibleTileInWordChoice.text.equals(refItemText) && firstAudibleTileInWordChoice.typeOfThisTileInstance.equals(refTileType)) {
                                correctButtonIndex = b;
                            }
                            break;
                        case "SYLLABLE_TEXT":
                        case "SYLLABLE_AUDIO":
                            parsedChosenWordSyllableArray = syllableList.parseWordIntoSyllables(lopWordHashMap.find(chosenItemText));
                            // this needs to be word from wordlist w/the periods still in it
                            if (parsedChosenWordSyllableArray.get(0).text.equals(refItemText)) {
                                correctButtonIndex = b;
                            }
                            break;
                        case "TILE_UPPER":
                            firstAudibleTileInWordChoice = firstAudibleTile(fourWordChoices.get(b));
                            if (refItemText != null && refItemText.equals(firstAudibleTileInWordChoice.upper)) {
                                correctButtonIndex = b;
                            }
                            break;
                        case "WORD_TEXT":
                        case "WORD_IMAGE":
                        case "WORD_AUDIO":
                        case "WORD_VIDEO":
                            if (refItemText != null && refItemText.equals(chosenItemText)) {
                                correctButtonIndex = b;
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case "SYLLABLE_TEXT":
                    if (refItemText != null && refItemText.equals(chosenItemText)) {
                        correctButtonIndex = b;
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void respondToSelection(int justClickedItem) {

        int answerChoiceIndex = justClickedItem - 1; //  justClickedItem uses 1 to 4, answerChoiceIndex uses the array ID (between [0] and [3]

        if (answerChoiceIndex==correctButtonIndex) {
            // Good job!

            if (sendAnalytics) {
                // report time and number of incorrect guesses
                String gameUniqueID = country.toLowerCase().substring(0, 2) + challengeLevel + syllableGame;
                Properties info = new Properties().putValue("Time Taken", System.currentTimeMillis() - levelBegunTime)
                        .putValue("Number Incorrect", incorrectOnLevel)
                        .putValue("Correct Answer", refTile)
                        .putValue("Grade", studentGrade);
                for (int i = 0; i < 3; i++) {
                    if (!incorrectAnswersSelected.get(i).equals("")) {
                        info.putValue("Incorrect_" + (i + 1), incorrectAnswersSelected.get(i));
                    }
                }
                Analytics.with(context).track(gameUniqueID, info);
            }

            recordAttempt(true, 1);
            endRound(answerChoiceIndex);

            //JP: Added switch statement to determine which method to call: tile or word
            switch (refType) {
                case "SYLLABLE_TEXT":
                case "SYLLABLE_AUDIO":
                    if (hasSyllableAudio) {
                        playGameSoundThenActiveSyllableClip(true,false);
                    } else {
                        playCorrectSound();
                    }
                    break;
                case "TILE_LOWER":
                case "TILE_UPPER":
                case "TILE_AUDIO":
                    playGameSoundThenActiveTileClip(true, false);
                    break;
                case "WORD_TEXT":
                case "WORD_IMAGE":
                case "WORD_AUDIO":
                    playGameSoundThenActiveWordClip(true,false);
                case "WORD_VIDEO":
                    playGameSoundThenActiveWordVideo(true, false);
            }

        } else {
            recordAttempt(false, 0);
            incorrectOnLevel += 1;
            if(secondChances) {
                playIncorrectSound();
            } else {
                endRound(correctButtonIndex);
                }
                // @ToDo...update so that you can pass correct or incorrect to these methods:
                // @ToDo...then would probably make sense to merge these two switch statements into one inside of endRound()
                switch (refType) {
                    case "SYLLABLE_TEXT":
                    case "SYLLABLE_AUDIO":
                        if (hasSyllableAudio) {
                            playGameSoundThenActiveSyllableClip(false,false);
                        }
                        break;
                    case "TILE_LOWER":
                    case "TILE_UPPER":
                    case "TILE_AUDIO":
                        playGameSoundThenActiveTileClip(false, false);
                        break;
                    case "WORD_TEXT":
                    case "WORD_IMAGE":
                    case "WORD_AUDIO":
                        playGameSoundThenActiveWordClip(false,false);
                    case "WORD_VIDEO":
                        playGameSoundThenActiveWordClip(false,false);
                }
            }

            for (int i = 0; i < 3; i++) {
                String item = incorrectAnswersSelected.get(i);
                if (item.equals(chosenItemText)) break;  // this incorrect answer already selected
                if (item.equals("")) {
                    incorrectAnswersSelected.set(i, chosenItemText);
                    break;
                }
            }
        }


    private void endRound(int answerChoiceIndex) {

        repeatLocked = false;
        setAdvanceArrowToBlue();

        for (int b = 0; b < GAME_BUTTONS.length; b++) {
            TextView nextButton = findViewById(GAME_BUTTONS[b]);
            nextButton.setClickable(false);
            if (b == answerChoiceIndex && !choiceType.equals("WORD_IMAGE")) {
                nextButton.setBackgroundColor(refColor);
                nextButton.setTextColor(Color.parseColor("#FFFFFF")); // white
            }
            if (b != answerChoiceIndex && choiceType.equals("WORD_IMAGE")) {
                nextButton.setBackgroundColor(Color.parseColor("#FFFFFF")); // white
            }
        }

        if (choiceType.equals("WORD_VIDEO")) {
            for (int b = 0; b < choiceVideos.length; b++) {
                if (b != answerChoiceIndex && choiceVideos[b] != null) {
                    choiceVideos[b].stopPlayback();
                    choiceVideos[b].setVisibility(View.INVISIBLE);
                }
            }
        }

    }


    public Tile firstAudibleTile(Word word) {
        ArrayList<Tile> wordParsedIntoTiles = tileList.parseWordIntoTiles(word.wordInLOP, word);
        Tile tileToReturn = wordParsedIntoTiles.get(0);
        if ((tileToReturn.typeOfThisTileInstance.equals("LV") && !wordParsedIntoTiles.get(1).typeOfThisTileInstance.equals("PC"))
                || tileToReturn.typeOfThisTileInstance.matches("(PC|AD|D|T)")) { // These are not first sounds, though they can be written first
            tileToReturn = wordParsedIntoTiles.get(1);
        }
        int i = 2;
        while (tileToReturn.typeOfThisTileInstance.matches("(PC|AD|D|T)")) {
            tileToReturn = wordParsedIntoTiles.get(i);
            i++;
        }
        return tileToReturn;
    }

    public void onChoiceClick(View view) {
        if (!view.isClickable()) return; // locked; the long-press listener keeps the view touchable
        respondToSelection(Integer.parseInt((String) view.getTag())); // KP
    }

    public void onRefClick(View view) {
        switch (refType) {
            case "SYLLABLE_TEXT":
            case "SYLLABLE_AUDIO":
                if (hasSyllableAudio) {
                    playActiveSyllableClip(false);
                }
                break;
            case "TILE_LOWER":
            case "TILE_UPPER":
            case "TILE_AUDIO":
                playActiveTileClip(false);
                break;
            case "WORD_TEXT":
            case "WORD_IMAGE":
            case "WORD_AUDIO":
                playActiveWordClip(false);
                break;
            case "WORD_VIDEO":
                playActiveWordVideo(false);
                break;
        }

    }

    public void playActiveTileClip(final boolean playFinalSound) {
        super.tileAudioPress(playFinalSound, refTile);
    }

    private void playActiveSyllableClip(final boolean playFinalSound) { // We chose not to implement the Media Player option for syllable audio
        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();

        if (syllableAudioIDs.containsKey(refSyllable.audioName)) {
            gameSounds.play(syllableAudioIDs.get(refSyllable.audioName), 1.0f, 1.0f, 2, 0, 1.0f);
        }
        soundSequencer.postDelayed(new Runnable() {
            public void run() {
                if (playFinalSound) {
                    repeatLocked = false;
                    playCorrectFinalSound();
                } else {
                    if (repeatLocked) {
                        setAllGameButtonsClickable();
                    }
                    if (uponMastery == 1 || !celebratingNow){
                        setOptionsRowClickable();
                    }
                }
            }
        }, refSyllable.duration);

    }

    private void playCorrectSound() {
        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();

        gameSounds.play(correctSoundID, 1.0f, 1.0f, 1, 0, 1.0f);
        soundSequencer.postDelayed(new Runnable() {
            public void run() {
                if (repeatLocked) {
                    setAllGameButtonsClickable();
                }
                if (uponMastery == 1 || !celebratingNow){
                    setOptionsRowClickable();
                }
            }
        }, 925);
    }

    private void playGameSoundThenActiveSyllableClip(boolean correctAnswer, final boolean playFinalSound) {
        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();

        if (correctAnswer) {
            gameSounds.play(correctSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        } else {
            gameSounds.play(incorrectSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        }

        soundSequencer.postDelayed(new Runnable() {
            public void run() {
                playActiveSyllableClip(playFinalSound);
                if (repeatLocked) {
                    setAllGameButtonsClickable();
                }
                if (uponMastery == 1 || !celebratingNow){
                    setOptionsRowClickable();
                }
            }
        }, correctSoundDuration);
    }

    public void playGameSoundThenActiveTileClip(boolean correctAnswer, final boolean playFinalSound) {

        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();

        if (correctAnswer) {
            gameSounds.play(correctSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        } else {
            gameSounds.play(incorrectSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        }

        soundSequencer.postDelayed(new Runnable() {
            public void run() {
                playActiveTileClip(playFinalSound);
                if (repeatLocked) {
                    setAllGameButtonsClickable();
                }
                if (uponMastery == 1 || !celebratingNow){
                    setOptionsRowClickable();
                }
            }
        }, correctSoundDuration);
    }

    public void clickPicHearAudio(View view) {
        super.clickPicHearAudio(view);
    }

    public void goBackToEarth(View view) {
        super.goBackToEarth(view);
    }

    public void playAudioInstructions(View view) {
        if (getAudioInstructionsResID() > 0) {
            super.playAudioInstructions(view);
        }
    }

    private void prepareVideo(VideoView view, Start.Word word, boolean previewOnly) {
        int rawId = getResources().getIdentifier(word.wordInLWC + "_v", "raw", getPackageName());
        if (view == null || rawId == 0) {
            if (view != null) view.setVisibility(View.INVISIBLE);
            return;
        }
        view.setVisibility(View.VISIBLE);
        if (previewOnly) {
            view.setOnPreparedListener(mp -> {
                mp.setLooping(false);
                mp.setVolume(0f, 0f);
            });
            view.setOnCompletionListener(mp -> view.seekTo(1)); // back to first frame when done
        }
        view.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + rawId));
        if (previewOnly) {
            view.seekTo(1); // queued until prepared; displays the first frame
        }
    }

    private void playChoicePreview(int index) {
        for (int i = 0; i < choiceVideos.length; i++) {
            VideoView v = choiceVideos[i];
            if (v == null) continue;
            if (i == index) {
                v.seekTo(0);
                v.start();
            } else if (v.isPlaying()) {
                v.pause();
                v.seekTo(1);
            }
        }
    }

    private void chooseRefWord() {
        int tries = 0;
        do {
            chooseWord();
            tries++;
        } while (requireVideoRef && !refWord.hasVideo && tries < 500);
    }

    private void finishReferencePlayback(boolean playFinalSound) {
        if (playFinalSound) {
            repeatLocked = false;
            playCorrectFinalSound();
        } else {
            if (repeatLocked) {
                setAllGameButtonsClickable();
            }
            if (uponMastery == 1 || !celebratingNow) {
                setOptionsRowClickable();
            }
        }
    }

    private void playActiveWordVideo(final boolean playFinalSound) {
        /*setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();
        refVideo.setOnCompletionListener(mp -> finishReferencePlayback(playFinalSound));
        refVideo.setOnErrorListener((mp, what, extra) -> {
            finishReferencePlayback(playFinalSound);
            return true;
        });*/
        refVideo.seekTo(0);
        refVideo.start();
        finishReferencePlayback(playFinalSound);
    }

    private void playGameSoundThenActiveWordVideo(boolean correctAnswer, final boolean playFinalSound) {
        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();
        gameSounds.play(correctAnswer ? correctSoundID : incorrectSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        soundSequencer.postDelayed(() -> playActiveWordVideo(playFinalSound), correctSoundDuration);
    }

    /*private void playVideo(String resourceName) {
        VideoView video = findViewById(R.id.wordVideo);
        int rawId = getResources().getIdentifier(resourceName, "raw", getPackageName());
        if (rawId == 0) {
            return; // no matching file; decide how to handle (log, fall back to image, etc.)
        }
        String path = "android.resource://" + getPackageName() + "/" + rawId;
        video.setVideoURI(Uri.parse(path));
        video.start();
    }*/
}
