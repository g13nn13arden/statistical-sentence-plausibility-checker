/**
 * @UES Smoothing
 * Takes the length of the input and performs the calculation 1/V^{length}
 * Results checked and verified 17/4
 * @author Glenn Barden
 * @version Final
 */

import java.io.*;

public class UES extends GUI implements Runnable{

String enteredSentence;

UES(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
        //BEGIN LIKELIHOOD CHECK
        Double power = 1.0;
        Double V = 1000000.0; //Number of words in Brown Corpus
        Double UES = 1.0;
        Double thresholdValueUES = 0.000000000000000000000007785211;
int length = 0;
String convert;
String acceptedEnteredSentence = enteredSentence;
    String enteredSentenceNoStops = acceptedEnteredSentence.replace (".", "");
String enteredSentenceNoCommas = enteredSentenceNoStops.replace (",", "");
String enteredSentenceNoExclamation = enteredSentenceNoCommas.replace ("!", "");
String enteredSentenceNoQuestion = enteredSentenceNoExclamation.replace ("?", "");
String enteredSentenceNoSpeech = enteredSentenceNoQuestion.replace ("\"", "");
String wholeSentence = enteredSentenceNoSpeech.replace ("-", " ");
    String[] words = wholeSentence.toLowerCase().split(" ");

        for(int i = 0; i <words.length;i++){
     length++;
}

for (int i=length; i>1 ; i--){
       String w0 = words[i-2];
    String w1 = words[i-1];
    String w0w1 = new String(w0+ " " +w1);
convert = Integer.toString(length);
power = Double.parseDouble(convert);
UES = (1.0/Math.pow(V,power));
if (UES>=thresholdValueUES){ //likely
   System.out.println("UES: The probability of this sentence is: "+UES
+". This sentence is likely.");
   }
   else{ //unlikely
   System.out.println("UES: The probability of this sentence is: "+UES
+". This sentence is unlikely.");
   }
elapseLikelihoodTime = System.currentTimeMillis()-startLikelihoodTime ; //Stop timer
break;
//End uniform event space (UES)
}
     }
}
//}END
