package com.fortitude.shamsulkarim.ieltsfordory.data.source;


import android.content.Context;
import android.database.Cursor;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IELTSWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.CopyOnWriteArrayList;

public class IELTSDataSource extends DataSource{
    private final static int LEARNED_COLL = 3;
    private final static int FAVORITE_COLL = 2;
    private final static int POSITION_COLL = 0;
    private final CopyOnWriteArrayList<String> learnedStates;
    private final int WORD_SIZE;
    private String[] wordArray, translationArray, grammarArray, pronunArray, example1array, example2array, example3Array, vocabularyType;
    private String[] wordsArraySL, translationArraySL, example1arraySL, example2ArraySL, example3ArraySL;

    private int[] position;
    private final boolean isChecked;
    private final IELTSWordDatabase database;
    private final Context context;
    private final CopyOnWriteArrayList<String> favoriteStates;
    private final CopyOnWriteArrayList<Integer> databasePosition;
    private final String secondLanguage;

    public IELTSDataSource(Context context) {
        super(context);
        this.context = context;
        WORD_SIZE = context.getResources().getStringArray(R.array.IELTS_words).length;

        database = IELTSWordDatabase.getInstance(context);

        favoriteStates = new CopyOnWriteArrayList<>();
        databasePosition = new CopyOnWriteArrayList<>();
        learnedStates = new CopyOnWriteArrayList<>();
        isChecked =   sp.getBoolean("isIELTSActive",true);
        secondLanguage = sp.getString("secondlanguage","english");
        getFavoritePosition();
        initArray();

    }

    public int getLearnedWordCount(){

        getFavoritePosition();

        return learnedStates.size();

    }

    public void getFavoritePosition(){
        favoriteStates.clear();
        learnedStates.clear();
        databasePosition.clear();
        Cursor res = database.getData();
        while (res.moveToNext()){
            favoriteStates.add(res.getString(FAVORITE_COLL));
            learnedStates.add(res.getString(LEARNED_COLL));
            databasePosition.add(res.getInt(POSITION_COLL));
        }
        res.close();
    }

    public int getIELTSDatabaseSize(){


        int size = 0;

        Cursor res = database.getData();
        while (res.moveToNext()){


            size++;
        }
        res.close();
        return size;
    }

    private void initArray(){

        wordArray = context.getResources().getStringArray(R.array.IELTS_words);
        translationArray = context.getResources().getStringArray(R.array.IELTS_translation);
        grammarArray = context.getResources().getStringArray(R.array.IELTS_grammar);
        pronunArray = context.getResources().getStringArray(R.array.IELTS_pronunciation);
        example1array = context.getResources().getStringArray(R.array.IELTS_example1);
        example2array = context.getResources().getStringArray(R.array.IELTS_example2);
        example3Array = context.getResources().getStringArray(R.array.IELTS_example3);
        vocabularyType = context.getResources().getStringArray(R.array.IELTS_level);
        position = context.getResources().getIntArray(R.array.IELTS_position);


        // Translation
        wordsArraySL =       context.getResources().getStringArray(R.array.IELTS_words_sp);
        translationArraySL = context.getResources().getStringArray(R.array.IELTS_translation_sp);
        example1arraySL =    context.getResources().getStringArray(R.array.IELTS_example1_sp);
        example2ArraySL =    context.getResources().getStringArray(R.array.IELTS_example2_sp);
        example3ArraySL =    context.getResources().getStringArray(R.array.IELTS_example3_sp);

    }



    private List<Word> listWords (int startPoint , int beginnerNumber){
        //Todo define isLearned

        List<Word> wordList = new ArrayList<>();

        if(isChecked){

            for(int i = startPoint; i < beginnerNumber; i++){

                Word word = new Word(wordArray[i], translationArray[i],"", pronunArray[i], grammarArray[i], example1array[i], example2array[i], example3Array[i], vocabularyType[i], position[i], stateAt(learnedStates, i), stateAt(favoriteStates, i));


                if(!secondLanguage.equalsIgnoreCase("english")){


                    word.setWordSL(wordsArraySL[i]);
                    word.setTranslationSL(translationArraySL[i]);
                    word.setExample1SL(example1arraySL[i]);
                    word.setExample2SL(example2ArraySL[i]);
                    word.setExample3SL(example3ArraySL[i]);

                }else {

                    word.setWordSL("");
                    word.setTranslationSL("");
                    word.setExample1SL("");
                    word.setExample2SL("");
                    word.setExample3SL("");

                }

                wordList.add(word);
            }

        }
        return wordList;
    }

    private String stateAt(CopyOnWriteArrayList<String> states, int index) {
        if (index < 0 || index >= states.size()) {
            return "false";
        }
        return states.get(index);
    }

    @Override
    public List<Word> getBeginnerWords() {
        int beginnerNumber = 0;

        if(isChecked){
            beginnerNumber = (int) getPercentageNumber(30, WORD_SIZE);
        }

        return listWords(0,beginnerNumber);
    }

    @Override
    public List<Word> getIntermediateWords() {
        int intermediateNumber = 0;
        int beginnerNumber = 0;

        if(isChecked){
            intermediateNumber = getPercentageNumber(40, WORD_SIZE);
            beginnerNumber = getPercentageNumber(30, WORD_SIZE);

        }

        return listWords(beginnerNumber,beginnerNumber+intermediateNumber);
    }

    @Override
    public List<Word> getAdvanceWords() {
        int intermediateNumber = 0;
        int beginnerNumber = 0;


        if(isChecked){

            intermediateNumber = getPercentageNumber(40, WORD_SIZE);
            beginnerNumber = getPercentageNumber(30, WORD_SIZE);
        }

        return listWords(beginnerNumber+intermediateNumber, WORD_SIZE);
    }


    public List<Word> getFavoriteWords(){

        List<Word> words = new ArrayList<>();
        words.addAll(getBeginnerWords().stream().filter( w -> w.isFavorite.equalsIgnoreCase("True")).collect(Collectors.toList()));
        words.addAll(getIntermediateWords().stream().filter(w -> w.isFavorite.equalsIgnoreCase("True")).collect(Collectors.toList()));
        words.addAll(getAdvanceWords().stream().filter(w -> w.isFavorite.equalsIgnoreCase("True")).collect(Collectors.toList()));
        return words;
    }

    public List<Word> getBeginnerFilteredWords(String isLearned){

        // returns learned or unlearned words based on parameter

        return getBeginnerWords().stream().filter( w -> w.isLearned.equalsIgnoreCase(isLearned)).collect(Collectors.toList());
    }

    public List<Word> getIntermediateFilteredWords(String isLearned){
        // returns learned or unlearned words based on parameter

        return getIntermediateWords().stream().filter(w -> w.isLearned.equalsIgnoreCase(isLearned)).collect(Collectors.toList());
    }
    public List<Word> getAdvanceFilteredWords(String isLearned){
        // returns learned or unlearned words based on parameter

        return getAdvanceWords().stream().filter(w -> w.isLearned.equalsIgnoreCase(isLearned)).collect(Collectors.toList());
    }
    public void updateFavorite(String id, String isFavorite){
        database.updateFav(id,isFavorite);
    }

    public void updateLearnState(String id, String isLearned){
        database.updateLearned(id,isLearned);
    }

    public int getBeginnerWordCount() {


        int beginnerCount = 0;

        if(isChecked){
            beginnerCount = (int) getPercentageNumber(30, WORD_SIZE);
        }

        return beginnerCount;
    }
    public int getIntermediateWordCount() {


        int beginnerCount = 0;


        if(isChecked){
            beginnerCount = getPercentageNumber(40, WORD_SIZE);

        }

        return beginnerCount;
    }
    public int getAdvanceWordCount() {

        int advanceCount = 0;

        if(isChecked){

            advanceCount = getPercentageNumber(30, WORD_SIZE);

        }

        return advanceCount;
    }
}
