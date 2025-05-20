package examples.BlackBox;

import java.io.IOException;
import java.io.OutputStream;


class ConvertedOutputStream extends OutputStream {

    final OutputStream outstream;
    private int prev = 0;

    ConvertedOutputStream(OutputStream var1) {
        this.outstream = var1;
    }

    @Override
    public void flush() throws IOException {
        this.outstream.flush();
    }

    @Override
    public void write(int var1) throws IOException {
        if (var1 == 10) {
            if (this.prev != 13) {
                this.outstream.write(13);
            }
        } else if (var1 == 13 && this.prev != 10) {
            this.outstream.write(10);
        }

        this.prev = var1;
        this.outstream.write(var1);
    }
}
