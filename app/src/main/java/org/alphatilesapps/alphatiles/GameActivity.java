package org.alphatilesapps.alphatiles;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Logger;

import static org.alphatilesapps.alphatiles.Start.MULTITYPE_TILES;
import static org.alphatilesapps.alphatiles.Start.SILENT_PRELIMINARY_TILES;
import static org.alphatilesapps.alphatiles.Start.colorList;
import static org.alphatilesapps.alphatiles.Start.differentiatesTileTypes;
import static org.alphatilesapps.alphatiles.Start.gameList;
import static org.alphatilesapps.alphatiles.Start.stageCorrespondenceRatio;
import static org.alphatilesapps.alphatiles.Start.stagesInUse;
import static org.alphatilesapps.alphatiles.Start.tileAudioIDs;
import static org.alphatilesapps.alphatiles.Start.placeholderCharacter;
import static org.alphatilesapps.alphatiles.Start.tileHashMap;
import static org.alphatilesapps.alphatiles.Start.tileList;
import static org.alphatilesapps.alphatiles.Start.tileStagesLists;
import static org.alphatilesapps.alphatiles.Start.wordList;
import static org.alphatilesapps.alphatiles.Start.wordStagesLists;
import static org.alphatilesapps.alphatiles.Start.correctFinalSoundID;
import static org.alphatilesapps.alphatiles.Start.correctSoundDuration;
import static org.alphatilesapps.alphatiles.Start.correctSoundID;
import static org.alphatilesapps.alphatiles.Start.gameSounds;
import static org.alphatilesapps.alphatiles.Start.incorrectSoundID;
import static org.alphatilesapps.alphatiles.Start.wordAudioIDs;
import static org.alphatilesapps.alphatiles.Start.uponMastery;

public abstract class GameActivity extends AppCompatActivity {

    // KP, Oct 2020
    Context context;
    MediaPlayer mp3;
    String className;
    String country;
    String scriptDirection;
    int gameNumber = 0;
    int playerNumber = -1;
    String playerString;
    int challengeLevel = -1;
    int stage = 7;
    String syllableGame;

    int gameColor;

    SharedPreferences prefs;
    String uniqueGameLevelPlayerModeStageID;
    int points;
    int globalPoints;
    int masteryLookBackWindow;
    int masteryRequiredAccuracy;
    int masteryMinAttempts;

    ArrayDeque<Integer> recentAttempts = new ArrayDeque<>();
    int recentAccuracy = 0;
    int totalAttempts = 0;
    String savedAttempts;

    int recentCorrectCount = 0;
    int totalCorrect;
    boolean masteryAchieved = false;
    boolean celebratingNow = false;

    char studentGrade;
    long levelBegunTime;
    int incorrectOnLevel = 0;
    ArrayList<String> incorrectAnswersSelected;

    Start.TileList cumulativeStageBasedTileList = new Start.TileList();
    Start.WordList cumulativeStageBasedWordList = new Start.WordList();
    Start.TileList previousStagesTileList = new Start.TileList();
    Start.WordList previousStagesWordList = new Start.WordList();

    boolean exclusive = true;
    ArrayList<Start.Tile> parsedRefWordTileArray;
    ArrayList<Start.Syllable> parsedRefWordSyllableArray;

    int visibleGameButtons;
    Start.Word refWord;
    Queue<String> lastXWords = new LinkedList<>();  // avoid reusing words too quickly


    boolean mediaPlayerIsPlaying = false;
    boolean repeatLocked = true;
    Handler soundSequencer;

    protected ProgressBar attemptsBar;
    protected ProgressBar accuracyBar;

    protected abstract int[] getGameButtons();

    protected abstract int[] getWordImages();

    protected abstract int getAudioInstructionsResID();

    protected abstract void hideInstructionAudioImage();

    private static final Logger LOGGER = Logger.getLogger(GameActivity.class.getName());

    // ===== DEBUG / TESTING OVERRIDE for chooseWord() =====
    private enum WordOverrideMode {
        OFF,            // A: normal chooseWord() selection
        SINGLE_WORD,    // B: always use OVERRIDE_SINGLE_WORD
        FROM_TEST_LIST  // C: random word from res/raw/aa_testlist.txt
    }

    private static final WordOverrideMode WORD_OVERRIDE_MODE = WordOverrideMode.OFF; // adjust WordOverrideMOde from OFF to SINGLE_WORD or FROM_TEST_LIST for testing
    private static final String OVERRIDE_SINGLE_WORD = "duck";       // LWC word used in SINGLE_WORD mode
    private static final String TEST_LIST_RESOURCE = "aa_testlist"; // res/raw/aa_testlist.txt (no extension)

    /*
     * This testing method can be run from onCreate() to make sure each word is parsed correctly into tiles
     * and recombined correctly from those tiles.
     * Uncomment the LOGGER.info(data) line to log this info for all of the words in the wordlist.
     * REMOVE calls to this testing method before building an app.
     */
    protected void testParsingAndCombining() {

        String data = "Word\tTiles Parsed\tTiles recombined\n";
        for(Start.Word thisWord : wordList){
            ArrayList<Start.Tile> thisParsedTileArray = tileList.parseWordIntoTiles(thisWord.wordInLOP, thisWord);
            ArrayList<Start.Tile> thisPreliminaryParsedTileArray = tileList.parseWordIntoTilesPreliminary(thisWord.wordInLOP, thisWord);
            ArrayList<String> thisParsedTileArrayStrings = new ArrayList<>();
            ArrayList<String> thisPreliminaryParsedTileArrayStrings = new ArrayList<>();
            for(Start.Tile tile : thisParsedTileArray) {
                thisParsedTileArrayStrings.add(tile.text);
            }
            for(Start.Tile tile : thisPreliminaryParsedTileArray) {
                thisPreliminaryParsedTileArrayStrings.add(tile.text);
            }

            String wordInLOPNoSyllableBreaks = thisWord.wordInLOP.replace(".", "");
            data += wordInLOPNoSyllableBreaks + "\t" + thisParsedTileArrayStrings + "\t" + combineTilesToMakeWord(thisParsedTileArray, thisWord, -1) + "\n";
            if(!wordInLOPWithStandardizedSequenceOfCharacters(thisWord).equals(wordInLOPNoSyllableBreaks)){
                LOGGER.info("Possible misparsing/combination; simple stacking differences are fine:  Wordlist word: " + wordInLOPNoSyllableBreaks + "\tTiles: " + thisParsedTileArrayStrings + "\tTiles combined: " + combineTilesToMakeWord(thisParsedTileArray, thisWord, -1) + "\n");
            }
            if(!wordInLOPWithStandardizedSequenceOfCharacters(thisWord).equals(combineTilesToMakeWord(thisPreliminaryParsedTileArray, thisWord, -1))){
                String combinedTiles = combineTilesToMakeWord(thisPreliminaryParsedTileArray, thisWord, -1);
                LOGGER.info("Preliminary parsing/combining error:  Final tiles combined: " + wordInLOPWithStandardizedSequenceOfCharacters(thisWord) + "\tFinal parsing: " + thisParsedTileArrayStrings + "\tFirst parsing: " + thisPreliminaryParsedTileArrayStrings + "\tPreliminary tiles combined: " + combineTilesToMakeWord(thisPreliminaryParsedTileArray, thisWord, -1) + "\n");
            }
        }
        LOGGER.info(data);
    }

    @Override
    protected void onCreate(Bundle state) {
        context = this;

        if (Start.langInfoList == null) {
            // Process was killed and restarted directly into this screen.
            // Relaunch from the beginning so static state gets repopulated.
            Intent intent = new Intent(this, Start.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return;
        }

        scriptDirection = Start.langInfoList.find("Script direction (LTR or RTL)");

        soundSequencer = new Handler(Looper.getMainLooper());
        OnBackPressedCallback back = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBackToEarth(null);
            }
        };
        this.getOnBackPressedDispatcher().addCallback(back);

        celebratingNow = false;

        // Values that define the game's (specific door's) structure; these values vary by game (door) but never change within a game (door)
        challengeLevel = getIntent().getIntExtra("challengeLevel", -1);
        int stagePlusExclusivity = getIntent().getIntExtra("stage", 71);
        if (stagePlusExclusivity >= 10) {
            stage = stagePlusExclusivity / 10;
            exclusive = ((stagePlusExclusivity % 10) == 0);
        } else {
            stage = stagePlusExclusivity;
        }
        syllableGame = getIntent().getStringExtra("syllableGame");
        gameNumber = getIntent().getIntExtra("gameNumber", 0);
        country = getIntent().getStringExtra("country");
        masteryLookBackWindow = getIntent().getIntExtra("masteryLookBackWindow", 20);
        masteryRequiredAccuracy = getIntent().getIntExtra("masteryRequiredAccuracy", 90);
        masteryMinAttempts = getIntent().getIntExtra("masteryMinAttempts", 20);

        // Values that persist for a player across all games
        playerNumber = getIntent().getIntExtra("playerNumber", -1);
        playerString = Util.returnPlayerStringToAppend(playerNumber);
        studentGrade = getIntent().getCharExtra("studentGrade", '0');

        // Values that track the player's performance
        prefs = getSharedPreferences(ChoosePlayer.SHARED_PREFS, MODE_PRIVATE);
        className = getClass().getName();
        uniqueGameLevelPlayerModeStageID = className + challengeLevel + playerString + syllableGame + stage;
        points = prefs.getInt(uniqueGameLevelPlayerModeStageID + "_points", 0);
        globalPoints = prefs.getInt(playerString + "_globalPoints", 0);
        totalAttempts = prefs.getInt(uniqueGameLevelPlayerModeStageID + "_totalAttempts", 0);
        savedAttempts = prefs.getString(uniqueGameLevelPlayerModeStageID + "_savedAttempts","");
        totalCorrect = prefs.getInt(uniqueGameLevelPlayerModeStageID + "_totalCorrect", 0);
        masteryAchieved = prefs.getBoolean(uniqueGameLevelPlayerModeStageID + "_masteryAchieved", false);

        deserializeRecentAttempts();

        recentCorrectCount = 0;

        for (int value : recentAttempts) {
            recentCorrectCount += value;
        }

        calculateRecentAccuracy();

        cumulativeStageBasedTileList.addAll(Start.SAD);
        for (int s = 0; s < stage; s++) {
            for (Start.Tile tile : tileStagesLists.get(s)) {
                if (!SILENT_PRELIMINARY_TILES.contains(tile)) {
                    cumulativeStageBasedTileList.add(tile);
                }
            }
            cumulativeStageBasedWordList.addAll(wordStagesLists.get(s));
        }
        sortTilesCanonical(cumulativeStageBasedTileList);
        sortWordsCanonical(cumulativeStageBasedWordList);

        previousStagesTileList.addAll(Start.SAD);
        for (int s = 0; s < (stage - 1); s++) {
            for (Start.Tile tile : tileStagesLists.get(s)) {
                if (!SILENT_PRELIMINARY_TILES.contains(tile)) {
                    previousStagesTileList.add(tile);
                }
            }
            previousStagesWordList.addAll(wordStagesLists.get(s));
        }
        sortTilesCanonical(previousStagesTileList);
        sortWordsCanonical(previousStagesWordList);

        if (scriptDirection.equals("RTL")) {
            forceRTLIfSupported();
        } else {
            forceLTRIfSupported();
        }
        // testParsingAndCombining(); // Helpful runtime check for complex tile parsing
        super.onCreate(state);

    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if(!Start.changeArrowColor) {
            setAdvanceArrowToBlue();
        }
    }

    public void goBackToEarth(View view) {
        Intent intent = getIntent();
        intent.setClass(context, Earth.class);    // so we retain the Extras
        startActivity(intent);
        finish();

    }

    public void goBackToChoosePlayer(View view) {

        if (mediaPlayerIsPlaying) {
            return;
        }
        startActivity(new Intent(context, ChoosePlayer.class));
        finish();

    }

    public void goToAboutPage(View view) {

        Intent intent = getIntent();
        intent.setClass(context, About.class);
        startActivity(intent);

    }

        protected void recordAttempt(boolean correct, int pointsIncrease) {

            totalAttempts++;
            int result = correct ? 1 : 0;
            recentAttempts.addLast(result);

            if (correct) {
                globalPoints += pointsIncrease; // points across all games for this player
                points += pointsIncrease; // points in this game-level combo for this player
                totalCorrect ++; // total right answers across all games for this player
                recentCorrectCount += result;

                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt(uniqueGameLevelPlayerModeStageID + "_points", points);
                editor.putInt(playerString + "_globalPoints", globalPoints);
                editor.putInt(uniqueGameLevelPlayerModeStageID + "_totalCorrect", totalCorrect);
                editor.apply();
            }
            if (recentAttempts.size() > masteryLookBackWindow) {
                int removed = recentAttempts.removeFirst(); //
                recentCorrectCount -= removed; // subtracts zero if removing incorrect answer, subtracts 1 if removing correct answer
            }
            updateView();
            ifMasteryThenWhat(); // only relevant for correct answers, but want recent update and updateView() before evaluating mastery
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(uniqueGameLevelPlayerModeStageID + "_totalAttempts",totalAttempts);
            editor.putInt(uniqueGameLevelPlayerModeStageID + "_recentCorrectCount",recentCorrectCount);
            editor.putBoolean(uniqueGameLevelPlayerModeStageID + "_masteryAchieved",masteryAchieved);
            editor.putString(uniqueGameLevelPlayerModeStageID + "_savedAttempts",serializeRecentAttempts());
            editor.apply();
        }

        protected void updateView() {

            TextView pointsEarned = findViewById(R.id.pointsTextView);
            pointsEarned.setText(String.valueOf(points));

            calculateRecentAccuracy();
            updateProgressBars();

        }
        protected void setUpInitialView() {
            // @ToDo - once working correctly, this needs to be added to all games

            TextView gameNumberBox = findViewById(R.id.gameNumberView);
            gameNumberBox.setText(String.valueOf(gameNumber));
            gameColor = Color.parseColor(colorList.get(Integer.parseInt(gameList.get(gameNumber - 1).color)));
            gameNumberBox.setBackgroundColor(gameColor);
            TextView pointsEarned = findViewById(R.id.pointsTextView);
            pointsEarned.setBackgroundColor(gameColor);
            TextView stageNumber = findViewById(R.id.stageLevelView);
            if (stagesInUse > 1) {
                stageNumber.setText(String.valueOf(stage)); // use stage number when more than one stage is in use
            } else {
                stageNumber.setText(String.valueOf("★")); // when stages isn't being used (when all words = stage 1), set to star
            }

            if (country.equals("Romania") || country.equals("Sudan") || country.equals("Malaysia") || country.equals("Iraq") || country.equals("Indonesia")) {
            } else {
                TextView challengeLevelBox = findViewById(R.id.challengeLevelView);
                int displayedChallengeLevel = Util.getDisplayedChallengeLevel(gameList.get(gameNumber - 1).country, challengeLevel);
                challengeLevelBox.setText(String.valueOf(displayedChallengeLevel));
            }
        }
         protected void calculateRecentAccuracy() {
             if (recentAttempts.size() == 0) {
                     recentAccuracy = 0;
                     return;
             }
             recentAccuracy = (recentCorrectCount * 100) / recentAttempts.size();
        }

        protected void updateProgressBars() {

            attemptsBar = findViewById(R.id.attemptsBar);
            accuracyBar = findViewById(R.id.accuracyBar);

            if (attemptsBar == null || accuracyBar == null) {
                return;
            }

            int baseColor = (gameColor != 0) ? gameColor : Color.BLACK;

            attemptsBar = findViewById(R.id.attemptsBar);
            accuracyBar = findViewById(R.id.accuracyBar);

            // Accuracy: yellow when under threshold reached, then game color
            int attemptsProgress = Math.min(totalAttempts, masteryMinAttempts);
            int attemptsPercent = (attemptsProgress * 100) / masteryMinAttempts;

            int attemptsColor;
            if (totalAttempts >= masteryMinAttempts) {
                attemptsColor = baseColor;
            } else {
                attemptsColor = Color.YELLOW;
            }

            attemptsBar.setProgress(attemptsPercent);
            attemptsBar.setProgressTintList(ColorStateList.valueOf(attemptsColor));

            // Accuracy: yellow when under required accuracy, green when at/over required accuracy
            int accuracyColor;
            if (recentAccuracy >= masteryRequiredAccuracy) {
                accuracyColor = baseColor;
            } else {
                accuracyColor = Color.YELLOW;
            }
            accuracyBar.setProgress(recentAccuracy);
            accuracyBar.setProgressTintList(ColorStateList.valueOf(accuracyColor));

        }
        protected void ifMasteryThenWhat() {

            if (totalAttempts >= masteryMinAttempts && recentAccuracy >= masteryRequiredAccuracy && !masteryAchieved) {

                masteryAchieved = true;
                celebratingNow = true;

                setOptionsRowUnclickable();
                setAllGameButtonsUnclickable();

                // LM >>> AH
                // uponMastery option 1:
                // Nothing happens; player keeps playing indefinitely

                // uponMastery option 2:
                // App returns player to Earth (player can re-enter game and will be returned to Earth again reaching mastery again)
                if (masteryAchieved && uponMastery == 2){

                    soundSequencer.postDelayed(new Runnable() {
                        public void run() {
                            Intent intent = getIntent();
                            intent.setClass(context, Earth.class); // so we retain the Extras
                            startActivity(intent);
                            finish();
                        }
                    }, correctSoundDuration);

                }
                // uponMastery option 3: app displays celebration screen and moves on to the next game where mastery has not been shown yet
                if (masteryAchieved && uponMastery == 3) {

                    setOptionsRowUnclickable();
                    setAllGameButtonsUnclickable();
                    soundSequencer.postDelayed(new Runnable() {
                        public void run() {
                            // Show celebration screen
                            Intent intent = getIntent();
                            intent.setClass(context, Celebration.class);
                            startActivity(intent);
                            finish();
                        }
                    }, correctSoundDuration + 1800);

                    // Then switch to next uncompleted game after 4 seconds
                    Timer nextScreenTimer = new Timer();
                    nextScreenTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            // Select and go to the next unfinished game to play
                            // If the game with gameNumber (gameNumber+1) has not been mastered, go to it. If mastered, check the next gameNumber
                            Intent intent = getIntent(); //gets intent that launched the current activity
                            String project = "org.alphatilesapps.alphatiles.";
                            boolean foundNextUncompletedGame = false;
                            int repeat = 0;

                            while (!foundNextUncompletedGame && repeat < gameList.size()) {
                                // Get the info about the next game

                                gameNumber = gameNumber + 1;
                                if (gameNumber - 1 < gameList.size()) {
                                    challengeLevel = Integer.parseInt(gameList.get(gameNumber - 1).level);
                                    if (gameList.get(gameNumber-1).stage.equals("-")) {
                                        stage = 1;
                                    } else {
                                        stage = Integer.parseInt(gameList.get(gameNumber - 1).stage);
                                    }
                                    syllableGame = gameList.get(gameNumber - 1).mode;
                                    country = gameList.get(gameNumber - 1).country;
                                } else {
                                    gameNumber = 1;
                                    challengeLevel = Integer.parseInt(gameList.get(0).level);
                                    if (gameList.get(0).stage.equals("-")) {
                                        stage = 1;
                                    } else {
                                        stage = Integer.parseInt(gameList.get(0).stage);
                                    }
                                    syllableGame = gameList.get(0).mode;
                                    country = gameList.get(0).country;
                                }
                                String activityClass = project + country;

                                try {
                                    intent.setClass(context, Class.forName(activityClass));
                                } catch (ClassNotFoundException e) {
                                    e.printStackTrace();
                                }

                                prefs = getSharedPreferences(ChoosePlayer.SHARED_PREFS, MODE_PRIVATE);
                                uniqueGameLevelPlayerModeStageID = activityClass + challengeLevel + playerString + syllableGame + stage;
                                masteryAchieved = prefs.getBoolean(uniqueGameLevelPlayerModeStageID + "_masteryAchieved", false);

                                if (!masteryAchieved) {
                                    foundNextUncompletedGame = true;
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putInt(playerString + "_globalPoints", globalPoints);
                                    editor.apply();
                                    intent.putExtra("challengeLevel", challengeLevel);
                                    intent.putExtra("stage", stage);
                                    intent.putExtra("syllableGame", syllableGame);
                                    intent.putExtra("gameNumber", gameNumber);
                                    intent.putExtra("country", country);
                                    intent.putExtra("masteryLookBackWindow", masteryLookBackWindow);
                                    intent.putExtra("masteryRequiredAccuracy", masteryRequiredAccuracy);
                                    intent.putExtra("masteryMinAttempts", masteryMinAttempts);
                                    // @ToDo Move grade from Earth to GameActivity?
                                    // intent.putExtra("studentGrade", grade);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    //keep looping
                                }
                                repeat++;
                            }

                            // If it's looped through all of the games and they're all complete, return to Earth
                            if (!foundNextUncompletedGame) {

                                intent.setClass(context, Earth.class); // so we retain the Extras
                                startActivity(intent);
                                finish();
                            }
                        }
                    }, 4500);
                }

        }

    }

     protected String serializeRecentAttempts() {

        StringBuilder sb = new StringBuilder();
        for (int value : recentAttempts) {
            sb.append(value);
        }

    return sb.toString();

    }

    protected void deserializeRecentAttempts() {

    recentAttempts.clear();

        for (char c : savedAttempts.toCharArray()) {

        recentAttempts.addLast(
                c == '1' ? 1 : 0);
    }
}

    protected void chooseWord() {
        boolean freshWord = false;

        while (!freshWord) { // Generates a new word if it got one of the last three tested words
            Random rand = new Random();

            // The stage assigned to this game may have no words in it, either by accident,
            // or due to the correspondence ratio or the first tile stage correspondence setting.
            // If this happens, ratchet the stage down to the highest stage with words.
            int local_stage = stage;
            while (wordStagesLists.get(local_stage - 1).isEmpty()) {
                local_stage--;
            }
            if (local_stage != stage) {
                LOGGER.info("chooseWord: stage reduced from " + stage + " to " + local_stage);
            }

            // remember the size of Stage 1, for use later in this function
            int stage1WordCount = wordStagesLists.get(0).size();

            if(local_stage == 1) {
                // Weight toward words with the highest correspondence ratio to stage 1 tiles
                double higherCorrespondenceThreshold  = stageCorrespondenceRatio + (1-stageCorrespondenceRatio)/2;
                Start.WordList higherCorrespondenceWords = new Start.WordList();
                Start.WordList lowerCorrespondenceWords = new Start.WordList();

                for (Start.Word word : wordStagesLists.get(0)) {
                    ArrayList<Start.Tile> tilesInThisWord = tileList.parseWordIntoTiles(word.wordInLOP, word);
                    int nonSADtilesInThisWord = tilesInThisWord.size();
                    int correspondingTiles = 0;
                    for (int t = 0; t < tilesInThisWord.size(); t++) {
                        Start.Tile aTileInThisWord = tilesInThisWord.get(t);
                        for (int a = 0; a < tileStagesLists.get(0).size(); a++) {
                            Start.Tile aTileInTheStage = tileStagesLists.get(0).get(a);
                            if (aTileInThisWord.text.equals(aTileInTheStage.text)) {
                                if (differentiatesTileTypes) {
                                    String aTileInTheStageType = aTileInTheStage.typeOfThisTileInstance;
                                    if (aTileInTheStageType.equals("SAD")) {
                                        nonSADtilesInThisWord--;
                                    }
                                    String aTileInThisWordType = aTileInThisWord.typeOfThisTileInstance;
                                    if (aTileInTheStageType.equals(aTileInThisWordType)) {
                                        correspondingTiles++;
                                        break;
                                    }
                                } else {
                                    correspondingTiles++;
                                    break;
                                }
                            }
                        }
                    }
                    if((double)correspondingTiles/nonSADtilesInThisWord >= higherCorrespondenceThreshold){
                        higherCorrespondenceWords.add(word);
                    } else {
                        lowerCorrespondenceWords.add(word);
                    }
                }

                if (stage1WordCount == 0) {
                    LOGGER.warning("chooseWord: can't proceed - stage 1 has no words");
                }

                int randomNumberForWeightingTowardHighCorrespondence = rand.nextInt(stage1WordCount);
                if (randomNumberForWeightingTowardHighCorrespondence < stage1WordCount * 0.5 || lowerCorrespondenceWords.isEmpty()) {
                    // Select a word with higher correspondence to stage 1 tiles (only tiles introduced so far)
                    int randomNumberForChoosingAHighCorrespondenceWord = rand.nextInt(higherCorrespondenceWords.size());
                    refWord = higherCorrespondenceWords.get(randomNumberForChoosingAHighCorrespondenceWord);
                } else {
                    // Select a word that corresponds to stage 1 at a lower ratio
                    int randomNumberForChoosingALowCorrespondenceWord = rand.nextInt(lowerCorrespondenceWords.size());
                    refWord = lowerCorrespondenceWords.get(randomNumberForChoosingALowCorrespondenceWord);
                }
            } else {
                // If stage > 1, weight toward words that are new in this stage
                int randomNumberForWeightingTowardNewWords = rand.nextInt(cumulativeStageBasedWordList.size());
                if (randomNumberForWeightingTowardNewWords < cumulativeStageBasedWordList.size() * 0.5) {
                    // Select a word that's added in the current stage 50% of the time
                    int randomNumberForChoosingANewWord = rand.nextInt(wordStagesLists.get(local_stage - 1).size());
                    refWord = wordStagesLists.get(local_stage - 1).get(randomNumberForChoosingANewWord);
                } else {
                    // Select a word that was added in any previous stage
                    int randomNumberForChoosingAnOlderWord = rand.nextInt(previousStagesWordList.size());
                    refWord = previousStagesWordList.get(randomNumberForChoosingAnOlderWord);
                }
            }

            // If this word isn't one of the X previously tested words, we're good
            // Assume a pool of 12 "last words", but if Stage 1 is smaller than 12,
            // use the number of words in Stage 1 less  1 so we always have a word).
            int sizeOfLastXWords = Math.min(stage1WordCount-1, 12);
            if (!lastXWords.contains(refWord.wordInLOP)) {
                freshWord = true;
                if(lastXWords.size() == sizeOfLastXWords) {
                    // Remove first word added
                    lastXWords.remove();
                }
                lastXWords.add(refWord.wordInLOP);
            } else {
                freshWord = false;
            }
        }
        applyTestingOverride();
    }

    /**
     * DEBUG / TESTING: optionally replaces the word chosen by chooseWord().
     * See WORD_OVERRIDE_MODE. Leaves refWord untouched if the override is off or fails.
     */
    private void applyTestingOverride() {

        String forcedWordLWC;

        switch (WORD_OVERRIDE_MODE) {
            case SINGLE_WORD:
                forcedWordLWC = OVERRIDE_SINGLE_WORD;
                break;
            case FROM_TEST_LIST:
                forcedWordLWC = pickRandomWordFromTestList();
                break;
            case OFF:
            default:
                return;
        }

        if (forcedWordLWC == null || forcedWordLWC.isEmpty()) {
            LOGGER.warning("chooseWord override " + WORD_OVERRIDE_MODE + " produced no word; using normal selection");
            return;
        }

        Start.Word forcedWord = Start.lwcWordHashMap.get(forcedWordLWC);
        if (forcedWord == null) {
            LOGGER.warning("chooseWord override word '" + forcedWordLWC + "' not in lwcWordHashMap; using normal selection");
            return;
        }

        refWord = forcedWord;
        LOGGER.info("chooseWord override (" + WORD_OVERRIDE_MODE + "): " + refWord.wordInLWC);
    }

    /** Reads aa_testlist.txt from this build variant's res/raw and returns one random entry, or null. */
    private String pickRandomWordFromTestList() {
        int resId = getResources().getIdentifier(TEST_LIST_RESOURCE, "raw", getPackageName());
        if (resId == 0) {
            LOGGER.warning(TEST_LIST_RESOURCE + ".txt not found in this build variant");
            return null;
        }

        List<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getResources().openRawResource(resId), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    words.add(line);
                }
            }
        } catch (IOException e) {
            LOGGER.warning("Error reading " + TEST_LIST_RESOURCE + ".txt: " + e.getMessage());
            return null;
        }
        if (words.isEmpty()) {
            return null;
        }
        return words.get(new Random().nextInt(words.size())); // 0 .. size-1
    }

    protected void setAllGameButtonsUnclickable() {
        for (int t = 0; t < visibleGameButtons; t++) {
            TextView gameTile = findViewById(getGameButtons()[t]);
            gameTile.setClickable(false);
        }
    }

    protected void setAllGameButtonsClickable() {
        for (int t = 0; t < visibleGameButtons; t++) {
            TextView gameTile = findViewById(getGameButtons()[t]);
            gameTile.setClickable(true);
        }
    }

    protected void setOptionsRowUnclickable() {
        ImageView wordImage = findViewById(R.id.wordImage); // note that wordImage is not part of the options row!! :(
        if (wordImage != null)
            wordImage.setClickable(false);
        if (!gameList.get(gameNumber-1).country.equals("Romania")&&!gameList.get(gameNumber-1).country.equals("Sudan")&&!gameList.get(gameNumber-1).country.equals("Malaysia")&&!gameList.get(gameNumber-1).country.equals("Indonesia")) {
            ImageView repeatImage = findViewById(R.id.repeatImage);
            repeatImage.setClickable(false);
        }
    }

    protected void setOptionsRowClickable() {
        ImageView wordImage = findViewById(R.id.wordImage); // note that wordImage is not part of the options row!! :(
        ImageView gamesHomeImage = findViewById(R.id.gamesHomeImage);
        gamesHomeImage.setClickable(true);
        if (wordImage != null)
            wordImage.setClickable(true);
        if (!gameList.get(gameNumber-1).country.equals("Romania")&&!gameList.get(gameNumber-1).country.equals("Sudan")&&!gameList.get(gameNumber-1).country.equals("Malaysia")) {
            ImageView repeatImage = findViewById(R.id.repeatImage);
            repeatImage.setClickable(true);
        }
    }

    protected void setAdvanceArrowToBlue() {
        ImageView repeatImage = findViewById(R.id.repeatImage);
        if(repeatImage == null) {
            return;
        }
        repeatImage.setBackgroundResource(0);
        repeatImage.setImageResource(R.drawable.zz_forward);
    }

    protected void setAdvanceArrowToGray() {
        if(!Start.changeArrowColor) {
            return;
        }
        ImageView repeatImage = findViewById(R.id.repeatImage);
        if(repeatImage == null) {
            return;
        }
        repeatImage.setBackgroundResource(0);
        repeatImage.setImageResource(R.drawable.zz_forward_inactive);
    }

    public void clickPicHearAudio(View view) {
        playActiveWordClip(false);
    }

    protected void playActiveWordClip(final boolean playFinalSound) {

        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();

        if (wordAudioIDs.containsKey(refWord.wordInLWC)) {
            gameSounds.play(wordAudioIDs.get(refWord.wordInLWC), 1.0f, 1.0f, 2, 0, 1.0f);
        }
        soundSequencer.postDelayed(new Runnable() {
            public void run() {
                if (playFinalSound) {
                    // Removing recordAttempt (updatePointsAndTrackers), as already run during onCreate, playAgain and recordAttempt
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
        }, refWord.duration);
    }

    protected void playGameSoundThenActiveWordClip(boolean correctAnswer, final boolean playFinalSound) {

        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();

        if (correctAnswer) {
            gameSounds.play(correctSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        } else {
            gameSounds.play(incorrectSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        }

        soundSequencer.postDelayed(new Runnable() {
            public void run() {
                setAllGameButtonsClickable();
                if (uponMastery == 1 || !celebratingNow){
                    setOptionsRowClickable();
                }
                playActiveWordClip(playFinalSound);
            }
        }, correctSoundDuration);
    }

    protected void playIncorrectSound() {

        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();
        gameSounds.play(incorrectSoundID, 1.0f, 1.0f, 3, 0, 1.0f);
        setAllGameButtonsClickable();
        setOptionsRowClickable();
    }

    protected void playCorrectFinalSound() {

        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();
        gameSounds.play(correctFinalSoundID, 1.0f, 1.0f, 1, 0, 1.0f);
        setAllGameButtonsClickable();
        if (uponMastery == 1 || !celebratingNow){
            setOptionsRowClickable();
        }
    }

    public void playAudioInstructions(View view) {
        if (mediaPlayerIsPlaying){
            mp3.stop();
            mp3.release();
            mediaPlayerIsPlaying = false;
            setAllGameButtonsClickable();
            setOptionsRowClickable();
            return;
        }
        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();
        mediaPlayerIsPlaying = true;
        mp3 = MediaPlayer.create(this, getAudioInstructionsResID());
        mp3.start();
        mp3.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp3) {
                mediaPlayerIsPlaying = false;
                setAllGameButtonsClickable();
                setOptionsRowClickable();
                mp3.release();
            }
        });

    }

    public void tileAudioPress(final boolean playFinalSound, Start.Tile tile) {
        if(!isReadyToPlayTileAudio() || !tileShouldPlayAudio(tile)) {
            return;
        }

        setAllGameButtonsUnclickable();
        setOptionsRowUnclickable();
        playTileAudio(playFinalSound, tileAudioNumber(tile), -1);
    }

    protected boolean isReadyToPlayTileAudio() {
        if(mediaPlayerIsPlaying) {
            return false;
        }

        return true;
    }

    protected boolean tileShouldPlayAudio(Start.Tile tile) {
        // make sure audio can be found
        if (tile.audioForThisTileType.equals("X")) {
                return false;
        }

        return true;
    }

    protected int tileAudioNumber(Start.Tile tile) {
        String audioName = tile.getAudioNameAccountingForMultitypeSymbols();
        return tileAudioIDs.get(audioName);
    }

    protected void playTileAudio(boolean playFinalSound, int audioNumber, int audioDuration) {
        playTileAudioSoundPool(playFinalSound, audioNumber,audioDuration);
    }

    private void playTileAudioSoundPool(final boolean playFinalSound, int audioID, int audioDuration) {     //JP: for SoundPool, for tile audio
        gameSounds.play(audioID, 1.0f, 1.0f, 2, 0, 1.0f);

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
        }, audioDuration);
    }

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
    private void forceRTLIfSupported() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
    }

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
    private void forceLTRIfSupported() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        }
    }

    protected void fixConstraintsRTL(int gameID) {
        ConstraintLayout constraintLayout = findViewById(gameID);
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(constraintLayout);
        constraintSet.connect(R.id.gamesHomeImage, ConstraintSet.END, R.id.instructions, ConstraintSet.START, 0);
        constraintSet.connect(R.id.instructions, ConstraintSet.START, R.id.gamesHomeImage, ConstraintSet.END, 0);
        constraintSet.connect(R.id.repeatImage, ConstraintSet.START, R.id.instructions, ConstraintSet.END, 0);
        constraintSet.connect(R.id.instructions, ConstraintSet.END, R.id.repeatImage, ConstraintSet.START, 0);
        constraintSet.applyTo(constraintLayout);
    }

    /*
    This method takes the List of tiles that make up a word (or pseudoword) and assembles them into a String in the correct order.
    It supports assembly of complex vowels, which have components before and after/above/below the consonant pronounced before them
    When comparing words that have complex vowels, simple concatenation of tiles will not produce the correct string.
    Therefore, use this method rather than concatenating tiles.

    tilesInThisWordOption: The tile array being combined. It could be a wordlist word or an alternate word option
    tilesInWordListWord: The tile array for the target word list word. The word option tiles could be the same as this or one tile different.
    indexOfReplacedTile: default -1; If building a pseudoword, this is the index of the tile that has been replaced from the target word
    wordInLOP: The target word string, in the language of play
     */
    public static String combineTilesToMakeWord(List<Start.Tile> tilesInThisWordOption, Start.Word wordListWord, int indexOfReplacedTile) {
        if (tilesInThisWordOption.isEmpty()) {
            return "";
        }

        ArrayList<Start.Tile> tilesInWordListWord = tileList.parseWordIntoTiles(wordListWord.wordInLOP, wordListWord);
        StringBuilder builder = new StringBuilder();
        String previousConsonant = "";
        String previousDiacritics = "";
        String previousAboveOrBelowVowel = "";
        String previousString = "";
        Start.Tile previousTile = null;
        Start.Tile replacedTile = null;
        boolean replacingLVwithOtherV;
        boolean replacingOtherVwithLV;

        if (indexOfReplacedTile>-1){
            replacedTile = tilesInWordListWord.get(indexOfReplacedTile);
        }
        if(indexOfReplacedTile>0){
            previousTile = tilesInThisWordOption.get(indexOfReplacedTile-1);
            previousString = previousTile.text;
            if(previousString.contains(placeholderCharacter) && previousString.length()==2) { // Filter these placeholders out; keep the complex tile ones
                previousString = previousString.replace(placeholderCharacter, "");
            } else if (previousString.endsWith(placeholderCharacter) &&
                    (previousString.length() - previousString.replaceAll(placeholderCharacter, "").length()) > 1) { // More than one placeholder character in this tile, to portray medial complex vowel
                previousString = previousString.substring(0, previousString.length()-1);
            }
        }

        int index = 0;
        for (Start.Tile thisTile : tilesInThisWordOption) {
            String stringToAppend = thisTile.text;
            if(stringToAppend.contains(placeholderCharacter) && stringToAppend.length() == 2) { // Filter these placeholders out; keep the complex tile ones
                stringToAppend = stringToAppend.replace(placeholderCharacter, "");
            }
            if (thisTile.typeOfThisTileInstance.matches("(C|PC)")){
                previousConsonant = thisTile.text;
                previousAboveOrBelowVowel = ""; // Reset; new syllable
                previousDiacritics = ""; // Reset; new syllable
            }
            if(thisTile.typeOfThisTileInstance.matches("(D|AD)")) {
                previousDiacritics = thisTile.text;
                if(previousDiacritics.contains(placeholderCharacter) && previousAboveOrBelowVowel.length()==2) { // Filter these placeholders out; keep the complex tile ones
                    previousDiacritics = previousDiacritics.replace(placeholderCharacter, "");
                }
            }
            if(thisTile.typeOfThisTileInstance.matches("(AV|BV)")){
                previousAboveOrBelowVowel = thisTile.text;
                if(previousAboveOrBelowVowel.contains(placeholderCharacter) && previousAboveOrBelowVowel.length()==2) { // Filter these placeholders out; keep the complex tile ones
                    previousAboveOrBelowVowel = previousAboveOrBelowVowel.replace(placeholderCharacter, "");
                }
            }

            if(Objects.isNull(replacedTile) || replacedTile.text.isEmpty()){
                replacingLVwithOtherV = false;
                replacingOtherVwithLV = false;
            } else {
                replacingLVwithOtherV = replacedTile.typeOfThisTileInstance.equals("LV");
                replacingOtherVwithLV = tilesInThisWordOption.get(indexOfReplacedTile).typeOfThisTileInstance.equals("LV")
                                        && replacedTile.typeOfThisTileInstance.matches("(AV|BV|FV|V)");
            }

            if ((replacingLVwithOtherV && index == indexOfReplacedTile && (thisTile.typeOfThisTileInstance.matches("(AV|BV|FV|V)")))
            || (replacingOtherVwithLV && index==indexOfReplacedTile-1 && thisTile.typeOfThisTileInstance.matches("(C|PC)"))) {
                previousString = stringToAppend;
                previousTile = thisTile;
                // Don't append this string. (That would put FV, etc. in LV position or LV in FV,etc position)
            } else if (replacingLVwithOtherV && index == (indexOfReplacedTile + 1) && (previousTile.typeOfThisTileInstance.matches("(AV|BV|FV)"))) { // Combine unappended AV/BV/FV now and append
                stringToAppend = stringToAppend + previousString; // previousString = AV, BV, FV
                // ^Now it's in the right place.
                builder.append(stringToAppend);
            } else if (replacingLVwithOtherV && index == (indexOfReplacedTile + 1) && previousTile.typeOfThisTileInstance.equals("V")){
                stringToAppend = previousString.replace(placeholderCharacter, stringToAppend); // [LV+◌+FV], replace the placeholder with the consonant tile you are adding now
                builder.append(stringToAppend);
            } else if (replacingOtherVwithLV && index==indexOfReplacedTile) {
                builder.append(stringToAppend); // Add the LV first
                builder.append(previousString); // Now add the C
            } else {
                if (stringToAppend.contains(placeholderCharacter)) {
                    // Put the previous consonant and (optional) above/below vowel as the base of diacritics
                    // Or consonant and diacritics as the base of a vowel with a placeholder
                    // The stackInProperSequence() method will make some more fixes later if necessary
                    String base = "";
                    if(thisTile.typeOfThisTileInstance.matches("(D|AD)")){
                        base = previousConsonant + previousAboveOrBelowVowel.replace(placeholderCharacter, "");
                        stringToAppend = stringToAppend.replace(placeholderCharacter, base);
                    } else if (thisTile.typeOfThisTileInstance.matches("(AV|BV|FV|V)")){
                        base = previousConsonant + previousAboveOrBelowVowel.replace(placeholderCharacter, "") + previousDiacritics.replace(placeholderCharacter, "");
                        stringToAppend = stringToAppend.replace(placeholderCharacter, base);
                    } else if (thisTile.typeOfThisTileInstance.equals("LV")) { // Can happen in the sequence if we are replacing a vowel
                        base = previousConsonant + previousDiacritics.replace(placeholderCharacter, "");
                        stringToAppend = stringToAppend.replace(placeholderCharacter, "") + base;
                    }
                    builder.delete(builder.length() - base.length(), builder.length());
                }
                builder.append(stringToAppend);
                previousString = stringToAppend;
                previousTile = thisTile;
            }
            index++;
        }
        String processedString = builder.toString();
        return stackInProperSequence(processedString, wordListWord);
    }

    /*
    ADs (Above/Following Diacritics) should be placed above AVs (Above Vowels).
    If a gametiles list stores C+AD tiles, assembling these C+AD tiles with AV tiles or complex vowels
    will put ADs and AVS in the reverse order.
    This method fixes that.

    s: String to check and fix the stacking in, if necessary
     */
    public static String stackInProperSequence(String assembledWordInProgress, Start.Word wordListWord) {

        if (!assembledWordInProgress.isEmpty()) {

            String correctlyStackedString = assembledWordInProgress;
            ArrayList<String> prohibitedCharSequences = generateProhibitedCharSequences(wordListWord); // Check on the bad combinations in the target word

            if (!prohibitedCharSequences.isEmpty()) {
                for (int c1 = assembledWordInProgress.length()-2; c1 > -1; c1--) { // Start with the second to last char and last char, work backwards
                    int c2 = c1 + 1;
                    String this2CharSequence = String.valueOf(correctlyStackedString.charAt(c1)) + String.valueOf(correctlyStackedString.charAt(c2));
                    if (prohibitedCharSequences.contains(this2CharSequence)) {
                        String fixed2CharSequence = String.valueOf(correctlyStackedString.charAt(c2)) + String.valueOf(correctlyStackedString.charAt(c1));
                        correctlyStackedString = correctlyStackedString.replace(this2CharSequence, fixed2CharSequence);
                    }
                }
            }
            if (tileHashMap.containsKey(String.valueOf(correctlyStackedString.charAt(0)))
             || tileHashMap.containsKey(placeholderCharacter + String.valueOf(correctlyStackedString.charAt(0)))) {
                Start.Tile firstCharAsTile = tileHashMap.get(String.valueOf(correctlyStackedString.charAt(0)));
                if (firstCharAsTile==null) {
                    firstCharAsTile = tileHashMap.get(placeholderCharacter + String.valueOf(correctlyStackedString.charAt(0)));
                }
                if(firstCharAsTile.tileType.matches("(AV|BV|FV|AD)")) {
                    String wonkyBeginningSequence = String.valueOf(correctlyStackedString.charAt(0)) + String.valueOf(correctlyStackedString.charAt(1));
                    String bandagedBeginningSequence = String.valueOf(correctlyStackedString.charAt(1)) + String.valueOf(correctlyStackedString.charAt(0));
                    correctlyStackedString = correctlyStackedString.replaceFirst(wonkyBeginningSequence, bandagedBeginningSequence);
                }
            }
            return correctlyStackedString;
        }
        return assembledWordInProgress;
    }

    /*
    AVs should be stacked before ADs, not the other way around.
    ADs should not be placed on top of FVs, but only on top of a C+(AV)+(AD) base.
    This initializes the prohibitedCharSequences ArrayList with the prohibited stacking combinations in wordListWord.
     */
    public static ArrayList<String> generateProhibitedCharSequences(Start.Word wordListWord) {
        ArrayList<String> prohibitedCharSequences = new ArrayList<>();
        ArrayList<String> AVs = new ArrayList<>();
        ArrayList<String> ADs = new ArrayList<>();
        ArrayList<String> FVs = new ArrayList<>();
        ArrayList<String> BVs = new ArrayList<>();

        // Since we're going char by char, it's important that teams store their ADs by themselves (single chars) in the gametiles list, even if they also store them
        // attached to consonants.
        for (int i = 0; i < wordListWord.wordInLOP.replace(".", "").length(); i++) {
            Start.Tile thisTile = tileHashMap.get(String.valueOf(wordListWord.wordInLOP.replace(".", "").charAt(i)));
            if (thisTile == null) { // try with a placeholder prefix
                thisTile = tileHashMap.get(placeholderCharacter + String.valueOf(wordListWord.wordInLOP.replace(".", "").charAt(i)));
            }
            if (thisTile == null) { // try with a placeholder suffix
                thisTile = tileHashMap.get(String.valueOf(wordListWord.wordInLOP.replace(".", "").charAt(i)) + placeholderCharacter);
            }
            if (!(thisTile == null)) {
                String thisTileString = thisTile.text;
                String typeOfThisInstanceOfThisTile = "";
                if(MULTITYPE_TILES.contains(thisTileString)){
                    ArrayList<Start.Tile> parsedWordListWordTileArrayPreliminary = tileList.parseWordIntoTilesPreliminary(wordListWord.wordInLOP, wordListWord);

                    int preliminaryTileIndex = -1;
                    int cumulativeCharIndex = -1;
                    for (Start.Tile preliminaryTile : parsedWordListWordTileArrayPreliminary) { // Figure out which instance (0th, 1st, 2nd) of this char it is
                        cumulativeCharIndex += preliminaryTile.text.replace(placeholderCharacter, "").length();
                        preliminaryTileIndex++;
                        if(cumulativeCharIndex==i) {
                            break;
                        }
                    }
                    typeOfThisInstanceOfThisTile = tileList.getInstanceTypeForMixedTilePreliminary(preliminaryTileIndex, parsedWordListWordTileArrayPreliminary, wordListWord);
                } else {
                    typeOfThisInstanceOfThisTile = thisTile.tileType;
                }
                thisTileString = thisTileString.replace(placeholderCharacter, ""); // Remove any placeholders stored with single-char tiles
                switch (typeOfThisInstanceOfThisTile) {
                    case "AV":
                        AVs.add(thisTileString);
                        break;
                    case "AD":
                        ADs.add(thisTileString);
                        break;
                    case "FV":
                        FVs.add(thisTileString);
                        break;
                    case "BV":
                        BVs.add(thisTileString);
                        break;
                }
            }
        }

        // Add other non-ambiguous AV, AD, FV, and BV tiles to avoid
        for(Start.Tile tile : tileList) {
            if (!MULTITYPE_TILES.contains(tile.text) && tile.text.length()==1
            || (tile.text.contains(placeholderCharacter) && tile.text.length()==2)) {
                String thisTileString = tile.text.replace(placeholderCharacter, "");
                switch (tile.tileType) {
                    case "AV":
                        AVs.add(thisTileString);
                        break;
                    case "AD":
                        ADs.add(thisTileString);
                        break;
                    case "FV":
                        FVs.add(thisTileString);
                        break;
                    case "BV":
                        BVs.add(thisTileString);
                        break;
                }
            }
        }

        // Create and add the prohibited two-char sequences from this word
        for (int d = 0; d < ADs.size(); d++) {
            for (int v = 0; v < AVs.size(); v++) {
                prohibitedCharSequences.add(ADs.get(d) + AVs.get(v));
            }
        }
        for (int d = 0; d < ADs.size(); d++) {
            for (int v = 0; v < BVs.size(); v++) {
                prohibitedCharSequences.add(ADs.get(d) + BVs.get(v));
            }
        }
        for (int f = 0; f < FVs.size(); f++) {
            for (int d = 0; d < ADs.size(); d++) {
                if(!tileHashMap.containsKey(FVs.get(f) + ADs.get(d)) && !tileHashMap.containsKey(placeholderCharacter + FVs.get(f) + ADs.get(d))){
                    prohibitedCharSequences.add(FVs.get(f) + ADs.get(d));
                }
            }
        }
        for(int d = 0; d<ADs.size(); d++){
            prohibitedCharSequences.add("_" + ADs.get(d));
        }
        return prohibitedCharSequences;
    }

    /*
    Sometimes, the assembled version of words differs slightly from what's in the wordlist, because of invisible character stacking differences.
    This method takes a word and returns the parsed and reassembled version so that when compared to other assembled tile lists, it will match up.

    word: The word object whose wordInLOP you would like to represent in standardized assembled form
     */
    protected String wordInLOPWithStandardizedSequenceOfCharacters(Start.Word wordListWord) {

        ArrayList<Start.Tile> tilesInWordSpelledCorrectly = tileList.parseWordIntoTiles(wordListWord.wordInLOP, wordListWord);
        return combineTilesToMakeWord(tilesInWordSpelledCorrectly, wordListWord, -1);
    }

    // Sort by natural tile order in tileList — same technique Chile uses so
    // the keyboard reads in a consistent, linguistically meaningful order.
    // Build a text→index lookup first to avoid O(n²) searches in sort.
    // Notes above retained when moving method from Ethiopia.java to GameActivity.java
    public static void sortTilesCanonical(List<Start.Tile> tiles) {
        java.util.Map<String, Integer> tileOrder = new java.util.HashMap<>();
        for (int t = 0; t < Start.tileList.size(); t++) {
            tileOrder.putIfAbsent(Start.tileList.get(t).text, t);
        }
        tiles.sort((a, b) -> {
            int ia = tileOrder.getOrDefault(a.text, Integer.MAX_VALUE);
            int ib = tileOrder.getOrDefault(b.text, Integer.MAX_VALUE);
            return Integer.compare(ia, ib);
        });
    }

    public static void sortWordsCanonical(List<Start.Word> words) {
        java.util.Map<String, Integer> tileOrder = new java.util.HashMap<>();
        for (int t = 0; t < Start.tileList.size(); t++) {
            tileOrder.putIfAbsent(Start.tileList.get(t).text, t);
        }
        words.sort((w1, w2) -> {
            ArrayList<Start.Tile> tiles1 = tileList.parseWordIntoTiles(w1.wordInLOP, w1);
            ArrayList<Start.Tile> tiles2 = tileList.parseWordIntoTiles(w2.wordInLOP, w2);
            int minLen = Math.min(tiles1.size(), tiles2.size());
            for (int i = 0; i < minLen; i++) {
                int idx1 = tileOrder.getOrDefault(tiles1.get(i).text, Integer.MAX_VALUE);
                int idx2 = tileOrder.getOrDefault(tiles2.get(i).text, Integer.MAX_VALUE);
                if (idx1 != idx2) {
                    return Integer.compare(idx1, idx2);
                }
            }
            return Integer.compare(tiles1.size(), tiles2.size());
        });
    }

}