//4.3

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class GitWrapper {
    private String repoPath;

    public GitWrapper(String repoPath) {
        this.repoPath = repoPath;
    }

    public void init() throws IOException {
        Git.initializeRepo(repoPath);
    }

    public void add(String filePath) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            throw new IOException("File does not exist: " + filePath);
        }
        if (f.isDirectory()) {
            throw new IOException("Cannot add a directory: " + filePath);
        }

        Git.makeBlob(filePath, repoPath);
        Git.indexFile(filePath, repoPath);
    }

    public String commit(String author, String message) throws IOException {
        return Git.commit(repoPath, author, message);
    }


    public void checkout(String commitHash) throws IOException {
        String commitObjPath = repoPath + "/git/objects/" + commitHash;
        File commitObj = new File(commitObjPath);
        if (!commitObj.exists()) {
            throw new IOException("Commit object not found: " + commitHash);
        }

        String commitContent = Utils.readFile(commitObjPath);
        String rootTreeHash = readCommitField(commitContent, "tree:");
        if (rootTreeHash.equals("")) {
            throw new IOException("Commit is missing tree hash: " + commitHash);
        }

        clearWorkingDirectoryButKeepGit(repoPath);

        restoreTree(rootTreeHash);


        Utils.deleteFile(repoPath + "/git/HEAD");
        Utils.makeFile(repoPath + "/git/HEAD", commitHash);
    }


}
