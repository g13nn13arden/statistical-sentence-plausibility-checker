/**
 * @(#)Checker.java
 * @author Glenn Barden
 * @version Final 17/4/2010
 */

import java.awt.* ;
import java.awt.event.* ;
import java.awt.print.*;
import java.io.*;
import java.util.*;
import javax.swing.* ;
import javax.swing.filechooser.*;
import javax.swing.undo.UndoManager;

public class Checker extends GUI implements Runnable{

String enteredSentence;

Checker(String enteredSentence){
this.enteredSentence = enteredSentence;
}

    public void run() {
    //Import dictionary
File dictionaryFile = new File("Dictionary.txt");
StringBuffer contents = new StringBuffer();
BufferedReader dictionaryReader = null;
StringBuffer contents2 = new StringBuffer();
BufferedReader reader2 = null;

//BEGIN SPELL CHECK
/**
 * @Pre-Condition
 * A string must be input
 * @Post-Condition
 * A result must be displayed corresponding to the input
 */

//Read from file Dictionary.txt
try{
dictionaryReader = new BufferedReader(new FileReader(dictionaryFile));
String text = null;
while ((text = dictionaryReader.readLine()) != null){
contents.append(text).append(System.getProperty("line.separator"));
}
}
catch (FileNotFoundException e){
e.printStackTrace();
}
catch (IOException e){
e.printStackTrace();
}
finally{
try{
if (dictionaryReader != null){
dictionaryReader.close();
}
}
catch (IOException e){
e.printStackTrace();
}
}
String dictionary = contents.toString();
//Set input string as string without punctuation
String enteredSentenceNoStops = enteredSentence.replace (".", "");
String enteredSentenceNoCommas = enteredSentenceNoStops.replace (",", "");
String enteredSentenceNoExclamation = enteredSentenceNoCommas.replace ("!", "");
String enteredSentenceNoQuestion = enteredSentenceNoExclamation.replace ("?", "");
String enteredSentenceNoSpeech = enteredSentenceNoQuestion.replace ("\"", "");
String wholeSentence = enteredSentenceNoSpeech.replace ("-", " ");
String[] words = wholeSentence.toLowerCase().split (" ");

for (int i=0; i < words.length; i++){
if (words[i].isEmpty()){
     wrongWords.add("EMPTY STRING");
        }
    else if (dictionary.contains(words[i])){
        correctWords.add(words[i]);
        }
    else{
        wrongWords.add(words[i]);
        }
        }
    if (wrongWords.isEmpty()){ //Accept
        System.out.println("The string \"" + enteredSentence + "\" is accepted.
All words within the string are in the dictionary.");
        }
else if (wrongWords.contains("EMPTY STRING")){ //Reject empty string
    System.out.println("No string has been entered.");
    }
else if (wrongWords.size()==1){ //Reject single spelling mistake
    System.out.println("The string \"" + enteredSentence + "\" is rejected because there
is a spelling mistake in this document.\n" + "The word: \""+wrongWords.get(0)
+ "\" is spelt incorrectly.");
    }
else{ //Reject multiple spelling mistake
    System.out.println("The string is rejected because there are "+wrongWords.size()
+" spelling mistakes in this document.\n" + "The word: \""+wrongWords.get(0)
+ "\" is the first mistake.");
    }
}
}
//}END
