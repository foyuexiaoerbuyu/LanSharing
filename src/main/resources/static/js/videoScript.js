$(document).ready(function() {
    $("#uploadForm").submit(function(event) {
        event.preventDefault();
        let formData = new FormData(this);

        $.ajax({
            url: '/videos/upload',
            type: 'POST',
            data: formData,
            processData: false,
            contentType: false,
            success: function(response) {
                alert(response);
            },
            error: function() {
                alert("上传失败！");
            }
        });
    });

    $("#loadVideo").click(function() {
        const videoFile = $("#videoFile").val();
        if (videoFile) {
            const videoUrl = `/videos/videos/${videoFile}`;
            $("#videoSource").attr("src", videoUrl);
            $("#videoPlayer").show();
            $("#videoPlayer")[0].load(); // Reload the video player
        } else {
            alert("请输入视频文件名！");
        }
    });
});
