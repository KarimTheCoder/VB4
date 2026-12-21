package com.fortitude.shamsulkarim.ieltsfordory.adapters;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.GREWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IELTSWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.SATWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.TOEFLWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.ui.train.TrainFinishedActivity;
import com.google.android.material.button.MaterialButton;

import java.util.List;


public class TrainFinishedWordRecyclerView extends RecyclerView.Adapter<TrainFinishedWordRecyclerView.WordViewHolder>  {

    private final List<Word> words;
    private final static int WORD_VIEW_TYPE = 0;
    private final IELTSWordDatabase ieltsWordDatabase;
    private final TOEFLWordDatabase toeflWordDatabase;
    private final SATWordDatabase satWordDatabase;
    private final GREWordDatabase greWordDatabase;



    public TrainFinishedWordRecyclerView(Context context, List<Word> words){

        this.words = words;
        ieltsWordDatabase = new IELTSWordDatabase(context);
        toeflWordDatabase = new TOEFLWordDatabase(context);
        satWordDatabase = new SATWordDatabase(context);
        greWordDatabase = new GREWordDatabase(context);


    }


    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

       View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.train_finished_word_recycler_view,parent,false);

        return new WordViewHolder(view);



    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {

        Word item = words.get(position);
        holder.word.setText(item.getWord());
        holder.unlearnButton.setText(TrainFinishedActivity.unlearnButtonLabel(item.getIsLearned()));

        if(isTrue(item.getIsFavorite())){
            holder.favorite.setIconResource(R.drawable.ic_favorite_icon_active);
        } else {
            holder.favorite.setIconResource(R.drawable.ic_favorite_icon);
        }

    }

    public int getItemViewType(int position) {

        return WORD_VIEW_TYPE;


    }
    @Override
    public int getItemCount() {
        return words.size();
    }

    private static boolean isTrue(String value) {
        return "true".equalsIgnoreCase(value);
    }



    class WordViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{

        final MaterialButton unlearnButton;
        final MaterialButton favorite;
        Word mostMistakenWord;
        final TextView word;

        public WordViewHolder(View itemView) {
            super(itemView);


            unlearnButton = itemView.findViewById(R.id.train_finished_recycler_view_unlearn);
            favorite = itemView.findViewById(R.id.train_finished_recycler_view_favorite);
            word = itemView.findViewById(R.id.train_finished_recycler_view_word);

            favorite.setOnClickListener(this);
            unlearnButton.setOnClickListener(this);


        }


        private void setUnlearn(){
            if (mostMistakenWord == null || mostMistakenWord.vocabularyType == null) {
                return;
            }

            String nextState = TrainFinishedActivity.toggleLearnedState(mostMistakenWord.isLearned);
            String label = TrainFinishedActivity.unlearnButtonLabel(nextState);

            if(mostMistakenWord.vocabularyType.equalsIgnoreCase("IELTS")){
                mostMistakenWord.setIsLearned(nextState);
                ieltsWordDatabase.updateLearned(mostMistakenWord.position+"", nextState);
                unlearnButton.setText(label);
            }

            if(mostMistakenWord.vocabularyType.equalsIgnoreCase("TOEFL")){
                mostMistakenWord.setIsLearned(nextState);
                toeflWordDatabase.updateLearned(mostMistakenWord.position+"", nextState);
                unlearnButton.setText(label);
            }

            if(mostMistakenWord.vocabularyType.equalsIgnoreCase("SAT")){
                mostMistakenWord.setIsLearned(nextState);
                satWordDatabase.updateLearned(mostMistakenWord.position+"", nextState);
                unlearnButton.setText(label);
            }

            if(mostMistakenWord.vocabularyType.equalsIgnoreCase("GRE")){
                mostMistakenWord.setIsLearned(nextState);
                greWordDatabase.updateLearned(mostMistakenWord.position+"", nextState);
                unlearnButton.setText(label);
            }

        }
        @Override
        public void onClick(View v) {

            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION || position >= words.size()) {
                return;
            }

            mostMistakenWord = words.get(position);
            if (mostMistakenWord == null) {
                return;
            }

            String vocabularyType = mostMistakenWord.vocabularyType;
            String isFavorite = mostMistakenWord.isFavorite;
            int databasePosition = mostMistakenWord.position;

            //Toast.makeText(v.getContext(),vocabularyType,Toast.LENGTH_SHORT).show();


            if( v == unlearnButton){


                setUnlearn();
            }

            if( v == favorite){
                if (vocabularyType == null) {
                    return;
                }

                if(isTrue(isFavorite)){

                    if(vocabularyType.equalsIgnoreCase("IELTS")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon);
                        mostMistakenWord.setIsFavorite("false");
                        ieltsWordDatabase.updateFav(""+databasePosition,"false");


                    }

                    if( vocabularyType.equalsIgnoreCase("TOEFL")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon);
                        mostMistakenWord.setIsFavorite("false");
                        toeflWordDatabase.updateFav(""+databasePosition,"false");

                    }

                    if( vocabularyType.equalsIgnoreCase("SAT")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon);
                        mostMistakenWord.setIsFavorite("false");
                        satWordDatabase.updateFav(""+databasePosition,"false");

                    }

                    if( vocabularyType.equalsIgnoreCase("GRE")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon);
                        mostMistakenWord.setIsFavorite("false");
                        greWordDatabase.updateFav(""+databasePosition,"false");

                    }


                }else {

                    if(vocabularyType.equalsIgnoreCase("IELTS")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon_active);
                        mostMistakenWord.setIsFavorite("true");
                        ieltsWordDatabase.updateFav(""+databasePosition,"true");


                    }

                    if( vocabularyType.equalsIgnoreCase("TOEFL")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon_active);
                        mostMistakenWord.setIsFavorite("true");
                        toeflWordDatabase.updateFav(""+databasePosition,"true");

                    }

                    if( vocabularyType.equalsIgnoreCase("SAT")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon_active);
                        mostMistakenWord.setIsFavorite("true");
                        satWordDatabase.updateFav(""+databasePosition,"true");

                    }

                    if( vocabularyType.equalsIgnoreCase("GRE")){

                        favorite.setIconResource(R.drawable.ic_favorite_icon_active);
                        mostMistakenWord.setIsFavorite("true");
                        greWordDatabase.updateFav(""+databasePosition,"true");

                    }
                }
            }



        }
    }



}
