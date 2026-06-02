$path = "d:\zhangyt\zhangyt\code\fabaosi\ruoyi-vue-pro\qinlan-module-fabaosi\src\main\java\com\qinlan\module\fabaosi\service\formsubmission\FormSubmissionServiceImpl.java"
$content = [System.IO.File]::ReadAllText($path, [System.Text.Encoding]::UTF8)

# Add setRemark after setStatusText
$old = 'r.setStatusText(SubmissionStatusEnum.getStatusName(sub.getStatus()));'
$new = 'r.setStatusText(SubmissionStatusEnum.getStatusName(sub.getStatus()));
        r.setRemark(sub.getRemark());'
$content = $content -replace [regex]::Escape($old), $new.Replace('$', '$$')

[System.IO.File]::WriteAllText($path, $content, [System.Text.Encoding]::UTF8)
Write-Host "Done - Added setRemark to toResp"
