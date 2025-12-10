import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rahmat.post8_016pmob.Book
import com.rahmat.post8_016pmob.databinding.ItemBookBinding

class BookAdapter(
    private val list: ArrayList<Book>,
    private val onDelete: (Book) -> Unit,
    private val onCheck: (Book, Boolean) -> Unit,
    private val onItemClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemBookBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        with(holder.binding) {
            tvTitle.text = item.title
            tvDesc.text = item.desc
            tvDate.text = item.date

            // Matikan listener dulu agar tidak double-trigger
            checkDone.setOnCheckedChangeListener(null)
            checkDone.isChecked = item.done

            // Efek coret untuk tugas selesai
            if (item.done) {
                tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // Listener ceklis
            checkDone.setOnCheckedChangeListener { _, checked ->
                onCheck(item, checked)
            }

            // Tombol hapus
            btnDelete.setOnClickListener {
                onDelete(item)
            }

            // Klik item → edit
            root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun getItemCount(): Int = list.size
}
