#requires -Version 7.0
# Запуск только на локальной одноразовой базе после 01-schema и 02-demo.
# Регистрирует тестового пользователя. Данные профиля остаются в учебной базе.
param([Parameter(Mandatory)][ValidateRange(1,65535)][int]$Port,
      [Parameter(Mandatory)][switch]$FreshDemo)
if (!$FreshDemo) { throw 'Нужна новая локальная демонстрационная база' }
$ErrorActionPreference='Stop'
$api="http://127.0.0.1:$Port"
function CheckEndpoint($method,$path,$status=200,$body=$null){
$params=@{Uri=$api+$path;Method=$method;SkipHttpErrorCheck=$true}
if($null -ne $body){$params.Body=($body|ConvertTo-Json -Compress);$params.ContentType='application/json'}
$r=Invoke-WebRequest @params
Write-Host $method $path $r.StatusCode
if($r.StatusCode -ne $status){throw "Expected $status"}
if($r.Content -and $path -notmatch 'mp3'){return ($r.Content|ConvertFrom-Json -NoEnumerate)}
}
$c=CheckEndpoint GET '/api/v1/custom-places'
if($c.Count -ne 2 -or 'Учебная точка А' -notin $c.name -or 'Учебная точка Б' -notin $c.name -or 1 -notin $c.idCustomPlace -or 2 -notin $c.idCustomPlace){throw 'catalog'}
CheckEndpoint GET '/audio/test.mp3' | Out-Null
$r=CheckEndpoint GET '/api/routes/public'
if($r[0].places.Count -ne 2 -or $r[0].name -ne 'Пробная прогулка'){throw 'seed'}
$pass='Tt7!'+[guid]::NewGuid().ToString('N').Substring(0,8)
$account=@{name='TestWalk';phonenumber='70000000001';email='walk@example.org';password=$pass;confirmPassword=$pass}
$u=(CheckEndpoint POST '/api/auth/register' 201 $account).idUser
CheckEndpoint POST '/api/auth/register' 409 $account | Out-Null
CheckEndpoint POST '/api/auth/login' 200 @{login='TestWalk';password=$pass} | Out-Null
CheckEndpoint POST '/api/auth/login' 401 @{login='TestWalk';password='Invalid7!'} | Out-Null
$profile=CheckEndpoint GET "/api/profile/$u"
$profile.lastname='Demo'
CheckEndpoint PUT "/api/profile/$u" 200 $profile | Out-Null
$f="/api/favorites/$u"
CheckEndpoint POST "$f/1"
if((CheckEndpoint GET $f).Count -ne 1){throw 'fav'}
CheckEndpoint DELETE "$f/1"
if((CheckEndpoint GET $f).Count -ne 0){throw "favorite remains"}
$q="?userId=$u"
$route=@{name='Walk';description='demo';publicRoute=$false;placeIds=@(1,2)}
$id=(CheckEndpoint POST "/api/routes$q" 200 $route).idRoute
$a="/api/routes/$id"
CheckEndpoint GET "/api/routes/my$q" | Out-Null
CheckEndpoint GET "$a$q" | Out-Null
CheckEndpoint PUT "$a$q" 200 @{name='Edited';publicRoute=$false;description='x'} | Out-Null
CheckEndpoint POST "$a/places/1$q" 409 | Out-Null
CheckEndpoint DELETE "$a/places/2$q" | Out-Null
CheckEndpoint POST "$a/places/2$q" | Out-Null
CheckEndpoint PUT "$a/places/order$q" 400 @(2,2) | Out-Null
$order=CheckEndpoint PUT "$a/places/order$q" 200 @(2,1)
if($order.places[0].idCustomPlace -ne 2){throw 'order'}
$b='/api/completed-routes'
$q2="?idUser=$u"
CheckEndpoint PUT "$b/$id$q2" 204
if(!(CheckEndpoint GET "$b/$id$q2")){throw 'complete'}
CheckEndpoint GET "$b$q2" | Out-Null
if((CheckEndpoint GET "$b/count$q2") -ne 1){throw 'count'}
CheckEndpoint DELETE "$b/$id$q2" 204
CheckEndpoint DELETE "$a$q" 204
CheckEndpoint GET "$a$q" 404 | Out-Null
'OK'
