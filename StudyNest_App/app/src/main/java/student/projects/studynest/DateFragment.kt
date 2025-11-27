package student.projects.studynest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

// These are constant keys used for storing and retrieving fragment arguments in a Bundle.

// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

// DateFragment is a UI component that displays a part of the app's user interface.
class DateFragment : Fragment() {
    // Member variables to hold the parameters passed to this fragment.

    private var param1: String? = null
    private var param2: String? = null

    // Called when the fragment is first created.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { // Retrieve arguments passed to the fragment.
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }
    // Called to have the fragment instantiate its user interface view.
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_date, container, false)
    }

    // A companion object allows for factory methods and static-like members.
    companion object {

        // A factory method to create a new instance of this fragment with parameters.
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DateFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}