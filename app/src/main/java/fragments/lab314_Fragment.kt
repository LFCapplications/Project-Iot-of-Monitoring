package fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.labs_cefet.applaboratorio.R

//when I created the class lab314_Fragment : Fragment(R.Layout.screen2) I need to talk to compilor "hey, this is'nt a normal class
//but a real fragment. For do this, I need to add a heritage on the file .kt about the file screen2.xml. Doing this the button will
//open the correct screen.
class lab314_Fragment : Fragment(R.layout.screen2){

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){

        super.onViewCreated(view, savedInstanceState)
    }
}