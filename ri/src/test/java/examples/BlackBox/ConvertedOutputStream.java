package examples.BlackBox;

import java.io.IOException;
import java.io.OutputStream;


class ConvertedOutputStream extends OutputStream {

    final OutputStream outstream;
    private int prev = 0;

    ConvertedOutputStream(OutputStream outstream) {
        this.outstream = outstream;
    }

    @Override
    public void flush() throws IOException {
        this.outstream.flush();
    }

    @Override
    public void write(int prev) throws IOException {
        if (prev == 10) {
            if (this.prev != 13) {
                this.outstream.write(13);
            }
        } else if (prev == 13 && this.prev != 10) {
            this.outstream.write(10);
        }

        this.prev = prev;
        this.outstream.write(prev);
    }
}
